package za.gov.dedect.workflow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.querydsl.QPageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import za.gov.dedect.workflow.dao.NodeGroupRepository;
import za.gov.dedect.workflow.dao.NodeRepository;
import za.gov.dedect.workflow.dao.NodeTransitionRepository;
import za.gov.dedect.workflow.dao.StateRepository;
import za.gov.dedect.workflow.domain.*;
import za.gov.dedect.workflow.domain.enums.FlowType;
import za.gov.dedect.workflow.domain.enums.ProcessStatus;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.dto.map.DtoMapper;

import java.util.Date;
import java.util.List;

@Service
public class TransitionService extends AbstractRuntimeService {

    public static final String BACK = "-back";
    
    private static final Logger LOG = LoggerFactory.getLogger(TransitionService.class);

    @Autowired
    private NodeGroupRepository nodeGroupRepository;

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private NodeTransitionRepository nodeTransitionRepository;

    @Transactional
    public ProcessInstanceDto transitionToMessageNode(String businessKey, String messageName) {

        final Node messageNode = nodeRepository.findByNameAndFlowType(messageName, FlowType.MessageReceive);
       State state = null;
        if(messageNode.getName().equalsIgnoreCase("paid")){
            state = stateRepository.getByName("message-transition-paid");
        }

        if(messageNode.getName().equalsIgnoreCase("tax-directive")){
            state = stateRepository.getByName("message-tax-directive");
        }

        if(messageNode.getName().equalsIgnoreCase("payment-instruction-created")){
            state = stateRepository.getByName("message-payment-instruction-created");
        }
        if(messageNode.getName().equalsIgnoreCase("in_processing")){
            state = stateRepository.getByName("in_processing");
        }



        final Node node = nodeRepository.findByNameAndFlowType(messageName, FlowType.MessageReceive);
        Assert.notNull(node, String.format("Message node with name [%s], was not found.", messageName));
        
        return transition(businessKey, node, state, messageName);
    }
    
    @Transactional
    public ProcessInstanceDto transitionFromMessageNode(String businessKey, String messageName) {
        
        final Node messageNode = nodeRepository.findByNameAndFlowType(messageName, FlowType.MessageReceive);
        Assert.notNull(messageNode, String.format("Message node with name [%s], was not found.", messageName));
        
        List<Activity> activities = activityRepository.findActivityByBusinessKey(businessKey, new QPageRequest(0, 1));
                        
        final Node previousNode = activities.get(0).getStartNode();
        State state = stateRepository.getByName(messageNode.getName() + BACK);

        if(messageNode.getName().equalsIgnoreCase("paid")){
            state = stateRepository.getByName("done-and-close" + BACK);
        }
        
        return transition(businessKey, previousNode, state, messageName);
    }

    private ProcessInstanceDto transition(String businessKey, final Node node, State state, String messageName) throws AccessDeniedException {
        ProcessInstance instance = processInstanceRepository.getInstance(businessKey);
        Assert.notNull(instance, String.format("The Process with key [%s] was not found: ", businessKey));
        Assert.isTrue(!instance.getDeleted(), String.format("The Process with key [%s] has been deleted and can not be actioned", businessKey));

        //
        //        if(FlowType.MessageReceive!= messageNode.getFlowType()){
        //            Assert.isTrue(true,String.format("Message node with name [%s], must be a Message Driven Node.", messageName));
        //        }
        //If the role is null then anyone can send to this node
        if (node.getReceiveRole() != null) {
            final String requiredRole = node.getReceiveRole().getName();
            if (!getAuth().hasRole(requiredRole)) {
                final String errorMessage = String.format("Current user does not have the required role [%s] to transition to [%s]. ", requiredRole, node.getName());
                LOG.info(errorMessage);
                throw new AccessDeniedException(errorMessage);
            }
        }

        //-- we force create an activity from a non-exisitng transition here
        final Activity newActivity = createActivity(instance.getBusinessKey(), instance.getCurrentActivity().getTargetNode(), state, node);

        //-- create transition event
        transitionEventService.sendEvent(instance, "message-transition-" + messageName);

        ProcessInstanceDto processDone = DtoMapper.fromProcessInstance(doNormalNodeTransition(instance, newActivity));
        LOG.info(String.format("Completed normal flow of forking node for key [%s], to node [%s]", businessKey, newActivity.getTargetNode().getName()));
        return processDone;
    }

    @Transactional
    public ProcessInstanceDto transitionToNextNode(String businessKey, String stateName) {

        ProcessInstance instance = processInstanceRepository.getInstance(businessKey);

        Assert.notNull(instance, String.format("The Process with key [%s] was not found", businessKey));
        Assert.isTrue(!instance.getDeleted(), String.format("The Process with key [%s] has been deleted and can not be actioned", businessKey));

        NodeTransition trans = checkGetNodeTransition(instance.getCurrentActivity().getTargetNode().getName(), stateName, instance.getGroup().getName(), businessKey);

        final String requiredRole = trans.getStartNode().getRole().getName();
        if (!getAuth().hasRole(requiredRole)) {
            final String errorMessage = String.format("Current user does not have the required role [%s] to transition to [%s]. ", requiredRole, trans.getStartNode().getName());
            LOG.info(errorMessage);
            throw new AccessDeniedException(errorMessage);
        }

        if (instance.getAssignedUser() != null) {
            if (!getAuth().getName().equalsIgnoreCase(instance.getAssignedUser().getName())) {
                String errorMessage = String.format("Can not action. Process [%s], is assigned to user [%s]. ", instance.getGroup().getName() + ":" + instance.getBusinessKey(), instance.getAssignedUser().getName());
                LOG.info(errorMessage);
                throw new AccessDeniedException(errorMessage);
            }
        }

        final Activity newActivity = createActivity(instance.getBusinessKey(), trans.getStartNode(), trans.getState(), trans.getTargetNode());

        // Check if we are at a forking Node
        if (trans.getStartNode().getFlowType() == FlowType.Forking) {
            // A forking node can contain both Normal and Forking transitions.
            // Make sure all Forking transitions have run and completed, before
            // running any of the normal ones
            if (trans.getFlowType() == FlowType.Normal) {
                checkNormalFlowNowProceed(instance, trans);
                ProcessInstanceDto processDone = DtoMapper.fromProcessInstance(doNormalNodeTransition(instance, newActivity));
                LOG.info(String.format("Completed normal flow of forking node for key [%s], to node [%s]", businessKey, trans.getTargetNode().getName()));
                processDone.setActivityID(newActivity.getId());
                return processDone;
            }
            
            checkEligibleForForking(instance, trans);

            String newKey = String.format("%s-%s", instance.getBusinessKey(), instance.getChildren().size() + new Date().getTime());
            ProcessInstance newInstance = doStartProcess(instance, instance.getEmployer(), newKey, trans.getTargetNode().getGroup().getName());
            LOG.info(String.format("Completed forking flow of forking node for key [%s], to node [%s]. New sub-process key [%s]", businessKey, trans.getTargetNode().getName(), newInstance.getBusinessKey()));
            return DtoMapper.fromProcessInstance(newInstance);
        } else {
            ProcessInstanceDto result = DtoMapper.fromProcessInstance(doNormalNodeTransition(instance, newActivity));
            result.setActivityID(newActivity.getId());
            LOG.info(String.format("Completed normal transition for key [%s], to node [%s]. ", businessKey, trans.getTargetNode().getName()));
            return result;
        }
    }

    @Transactional
    private ProcessInstance doStartProcess(ProcessInstance parent, String employer, String businessKey, String groupName) {
        NodeGroup group = nodeGroupRepository.getByName(groupName);
        Assert.notNull(group, String.format("The group with name [%s] was not found: ", groupName));
        final String requiredRole = group.getStartNode().getRole().getName();

        if (!getAuth().hasRole(requiredRole)) {
            String error = String.format("Current user does not have the required role [%s] to start process [%s]. ", requiredRole, groupName);
            LOG.info(error);
            throw new AccessDeniedException(error);
        }
        ProcessInstance newInstance = createProcessInstance(parent, employer, businessKey, group);
        LOG.info(String.format("Started new Process for key [%s]", businessKey));
        return newInstance;
    }

    @Transactional
    private ProcessInstance doNormalNodeTransition(ProcessInstance instance, Activity activity) {
        instance.setCurrentActivity(activity);
        instance.setAssignedUser(null);
        instance.setAssignedDate(null);

        instance.setStatus(ProcessStatus.Running); //We know it's already running, this is to cater for when a message node moves it from Done
        instance = processInstanceRepository.save(instance);

        Node startNode = processInstanceRepository.getInstance(instance.getBusinessKey()).getCurrentActivity().getTargetNode();

        if (nodeTransitionRepository.findTransitionsByNode(startNode.getName()).isEmpty()) {
            instance.setStatus(ProcessStatus.Done);
            instance = processInstanceRepository.save(instance);
        }

        //-- send transition event
        transitionEventService.sendEvent(instance);
        LOG.info(String.format("doNormalNodeTransition for key [%s], to node [%s]", instance.getBusinessKey(), activity.getTargetNode().getName()));
        return instance;
    }

    private NodeTransition checkGetNodeTransition(String startNode, String stateName, String groupName, String businessKey) {
        NodeTransition trans = findNodeTransitionByStartNodeAndState(startNode, stateName);
        Assert.notNull(trans, String.format("The Process [%s] can not make any transitions from node [%s] given the state [%s]: ", groupName + ":" + businessKey, startNode, stateName));
        return trans;
    }

    private NodeTransition findNodeTransitionByStartNodeAndState(String startNode, String stateName) {
        return nodeTransitionRepository.getNextTransition(startNode, stateRepository.getByName(stateName));
    }

    private void checkEligibleForForking(ProcessInstance instance, NodeTransition trans) {
        Assert.isTrue(trans.getFlowType() == FlowType.Forking, String.format("Error in ProcessInstance [%s]: ", instance.getBusinessKey()));

        final Long targetProcessTypeId = trans.getTargetNode().getGroup().getId();
        for (ProcessInstance childProcess : instance.getChildren()) {
            if (childProcess.getGroup().getId().equals(targetProcessTypeId)) {
                String error = String.format("ProcessInstance [%s], can not start another sub-process of type [%s], when another has already started.", instance.getGroup().getName() + ":" + instance.getBusinessKey(), trans.getTargetNode().getGroup());
                LOG.info(error);
                throw new IllegalArgumentException(error);
            }
        }
    }

    private void checkNormalFlowNowProceed(ProcessInstance instance, NodeTransition trans) {
        //OK: The join is still exclusive. It's just the fork that is not
        for (ProcessInstance ins : instance.getChildren()) {
            if (ins.getStatus() == ProcessStatus.Running) {
                String error = String.format("The ProcessInstance [%s] is at a forking node. Some of it's sub-processes have NOT COMPLETED running. : ", instance.getGroup().getName() + ":" + instance.getBusinessKey());
                LOG.info(error);
                throw new IllegalArgumentException(error);
            }
        }
    }

}
