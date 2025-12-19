package za.gov.dedect.workflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import za.gov.dedect.workflow.dao.ActivityRepository;
import za.gov.dedect.workflow.dao.ProcessInstanceRepository;
import za.gov.dedect.workflow.domain.*;
import za.gov.dedect.workflow.dto.map.OnBehalfOfAuthentication;

public class AbstractRuntimeService {

    @Autowired
    protected TransitionEventService transitionEventService;

    @Autowired
    protected ProcessInstanceRepository processInstanceRepository;

    @Autowired
    protected ActivityRepository activityRepository;

    @Transactional
    public ProcessInstance createProcessInstance(ProcessInstance parent, String employer, String businessKey, NodeGroup group) {
        Assert.notNull(group, "The group to start process instance should not be null");
        Assert.notNull(group.getStartNode(), "The firstNode is not set for the this group yet. can not create instance.");

        ProcessInstance instance = new ProcessInstance(employer, businessKey, group);
        instance = processInstanceRepository.save(instance);

        Activity activity = createActivity(instance.getBusinessKey(), null, null, group.getStartNode());
        instance.setCurrentActivity(activity);

        if (parent != null) {
            parent.getChildren().add(instance);
            instance.setParent(parent);
        }

        //-- send transition event
        transitionEventService.sendEvent(instance);

        return processInstanceRepository.save(instance);
    }

    public ProcessInstance getInstanceByBusinessKey(String key) {
        return processInstanceRepository.getInstance(key);
    }

    protected OnBehalfOfAuthentication getAuth() {
        return (OnBehalfOfAuthentication) SecurityContextHolder.getContext().getAuthentication();
    }

    @Transactional
    protected Activity createActivity(String businessKey, Node startNode, State state, Node endNode) {
        final Activity activity = new Activity(processInstanceRepository.getInstance(businessKey), startNode, endNode, state);
        return activityRepository.save(activity);
    }

}
