package za.gov.dedect.workflow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import za.gov.dedect.workflow.dao.NodeGroupRepository;
import za.gov.dedect.workflow.dao.ProcessInstanceRepository;
import za.gov.dedect.workflow.domain.NodeGroup;
import za.gov.dedect.workflow.domain.ProcessInstance;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.dto.map.DtoMapper;

@Service
public class RuntimeService extends AbstractRuntimeService {

    public static final String BACK = "-back";

    private static final Logger LOG = LoggerFactory.getLogger(RuntimeService.class);

    @Autowired
    private NodeGroupRepository nodeGroupRepository;

    @Autowired
    private ProcessInstanceRepository processInstanceRepository;

    @Transactional
    public ProcessInstanceDto startProcess(String employer, String businessKey, String groupName) {
        return DtoMapper.fromProcessInstance(doStartProcess(null, employer, businessKey, groupName));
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
    public ProcessInstanceDto deleteProcessInstance(String businessKey) {
        ProcessInstance instance = processInstanceRepository.getInstance(businessKey);
        Assert.notNull(instance, String.format("The process instance %s cannot be deleted.", businessKey));
        processInstanceRepository.deleteInstance(businessKey);
        return DtoMapper.fromProcessInstance(processInstanceRepository.getInstance(businessKey));
    }

}
