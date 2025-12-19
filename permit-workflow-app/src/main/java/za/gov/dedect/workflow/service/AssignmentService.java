package za.gov.dedect.workflow.service;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import za.gov.dedect.workflow.dao.NodeRepository;
import za.gov.dedect.workflow.dao.ProcessInstanceRepository;
import za.gov.dedect.workflow.domain.Activity;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.ProcessInstance;
import za.gov.dedect.workflow.domain.ProcessUser;
import za.gov.dedect.workflow.domain.enums.ProcessStatus;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.dto.map.DtoMapper;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AssignmentService  {

    private static final Logger LOG = LoggerFactory.getLogger(AssignmentService.class);



    @Autowired
    private ProcessInstanceRepository processInstanceRepository;

    @Autowired
    private NodeRepository nodeRepository;

    @Transactional
    public ProcessInstanceDto assign(String businessKey, String assignee) {
        LOG.info("assigning process '{}' to user '{}'", businessKey, assignee);
        ProcessInstance instance = processInstanceRepository.getInstance(businessKey);
        Assert.notNull(instance, String.format("The ProcessInstance with key [%s] was not found: ", businessKey));

        ProcessUser assigneeUser = checkCreateUser(assignee);

        Activity act = instance.getCurrentActivity();
        final String requiredRole = act.getTargetNode().getRole().getName();


        // assignee has to be in role as well


        LOG.info(" assigning process '{}' to user '{}'", instance, assigneeUser);

        instance.setAssignedUser(assigneeUser);
        instance.setAssignedDate(LocalDateTime.now());

        instance = processInstanceRepository.save(instance);


        return DtoMapper.fromProcessInstance(instance);
    }

    @Transactional
    public ProcessUser checkCreateUser(String assignee) {
        UserSummaryDto userInfo;

        String errorMessage = String.format("The ProcessUser with name [%s] was not found: ", assignee);

        try {
            userInfo = identityService.getUserInfo(assignee);
        } catch (Exception e) {
            LOG.info(errorMessage);
            throw new AccessDeniedException(errorMessage);
        }

        if (userInfo == null) {
            throw new AccessDeniedException(errorMessage);
        }

        return identityService.checkCreateUser(userInfo);
    }

    @Transactional
    public ProcessInstanceDto unassign(String businessKey) {
        LOG.info("unassigning process '{}' by user '{}'", businessKey);
        ProcessInstance instance = processInstanceRepository.getInstance(businessKey);
        Assert.notNull(instance, String.format("The ProcessInstance with key [%s] was not found: ", businessKey));

        Activity act = instance.getCurrentActivity();
        final String requiredRole = act.getTargetNode().getRole().getName();


        LOG.info("User '{}' unassigning process '{}'", instance);

        instance.setAssignedUser(null);
        instance.setAssignedDate(null);

        return DtoMapper.fromProcessInstance(processInstanceRepository.save(instance));
    }

    @Transactional
    public List<ProcessInstanceDto> unassignAtNodeByAge(String node, Integer minutes) {
        LOG.info("unassigning instances at node '{}' by user '{}'", node);
        Node targetNode = nodeRepository.findByName(node);
        Assert.notNull(targetNode, String.format("The Node with name [%s] was not found: ", node));

        final String requiredRole = targetNode.getRole().getName();


        LocalDateTime assignedDate = LocalDateTime.now().minusMinutes(minutes);

        List<ProcessInstance> processInstances = processInstanceRepository.findByNodeStatusAndAssignedDate(targetNode, ProcessStatus.Running, assignedDate);

        List<ProcessInstance> processed = new ArrayList<>(processInstances.size());
        for (ProcessInstance processInstance : processInstances) {
            processInstance.setAssignedUser(null);
            processInstance.setAssignedDate(null);
            processed.add(processInstanceRepository.save(processInstance));
        }

        return DtoMapper.fromProcessInstances(processed);
    }

}
