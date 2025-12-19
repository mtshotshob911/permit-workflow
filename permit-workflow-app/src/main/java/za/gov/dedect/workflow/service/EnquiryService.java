package za.gov.dedect.workflow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.QPageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import za.gov.gpaa.ldap.service.dto.UserSummaryDto;
import za.gov.dedect.workflow.dao.*;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.ProcessInstance;
import za.gov.dedect.workflow.domain.ProcessUser;
import za.gov.dedect.workflow.dto.*;
import za.gov.dedect.workflow.dto.map.DtoMapper;
import za.gov.dedect.workflow.dto.map.NodeTransitionDtoMapper;
import za.gov.gpaa.userauth.client.UserAuthClient;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class EnquiryService extends AbstractRuntimeService {

    private static final Logger LOG = LoggerFactory.getLogger(EnquiryService.class);
    public static final String[] BPA_CRM_STATES = new String[]{"bpa-auto_calculation-bpa_printing", "bpa-sampling_review-routing_manual", "validation-routing_manual", "validations_check-bpa-printing", "payment_request-bpa-printing", "bpa-sampling_review_supervisor-approve_reject"};


    @Autowired
    private UserAuthClient userAuthClient;
    
    @Autowired
    private NodeTransitionRepository nodeTransitionRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private ProcessInstanceRepository processInstanceRepository;

    @Autowired
    private ProcessUserRepository processUserRepository;

    @Autowired
    private InboxDao inboxDao;

    @Autowired
    private ProcessInstanceDao processInstanceDao;




    public List<ProcessInstanceInboxTotalDto> getProcessInstanceInboxTotal(String role){
        LOG.info("Counting : ProcessInstance for role '{}'", role);
        List<ProcessInstanceInboxTotalDto> processInstanceInboxTotal = inboxDao.getProcessInstanceInboxTotal(role);
        for (ProcessInstanceInboxTotalDto processInstanceInboxTotalDto : processInstanceInboxTotal) {
            List<ProcessInstanceInboxTotalDto> processInstanceInboxBpaTotal = inboxDao.getProcessInstanceInboxBpaTotal(processInstanceInboxTotalDto.getCaseType(), role, Arrays.asList(BPA_CRM_STATES));
            if(!CollectionUtils.isEmpty(processInstanceInboxBpaTotal)){
                processInstanceInboxTotalDto.setBpaTotal(processInstanceInboxBpaTotal.get(0).getTotalCount());
            }
        }
        return processInstanceInboxTotal;
    }

    public List<NodeTransitionDto> findPossibleNodeTransitions(String businessKey) {
        String username = getAuth().getName();
        LOG.info("user '{}' finding transitions for business key: '{}'", username, businessKey);
        Node startNode = processInstanceRepository.getInstance(businessKey).getCurrentActivity().getTargetNode();
        return NodeTransitionDtoMapper.fromTransitionList(nodeTransitionRepository.findTransitionsByNode(startNode.getName()));
    }

    public List<ProcessInstanceDto> findAllProcessInstance(Integer page, Integer size) {
        String username = getAuth().getName();
        LOG.info("user '{}' finding process instances for page: '{}', size: '{}'", username, page, size);
        return DtoMapper.fromProcessInstances(processInstanceRepository.findAll(new QPageRequest(page, size)).getContent());
    }



    public List<ProcessInstanceDto> findProcessInstanceByRoleEmployerCaseType(String role, String caseType, Integer page, Integer size) {
        String username = getAuth().getName();
        LOG.info("user '{}' finding process instances for role: '{}' and case type : '{}' page: '{}', size: '{}'", username, role, page, size);
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));
        return processInstanceRepository.getProcessInstanceByCaseType(role,caseType,Arrays.asList(BPA_CRM_STATES), PageRequest.of(page, size));

    }

    public List<ProcessInstanceDto> findProcessInstanceByRoleAndEmployer(String role, Integer page, Integer size) {
        String username = getAuth().getName();
        LOG.info("user '{}' finding process instances for role: '{}' page: '{}', size: '{}'", username, role, page, size);
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));

        if (processUser.getInternalUser()) {
              return DtoMapper.fromProcessInstances(processInstanceRepository.findProcessInstanceUnnassignedByRole(role, new QPageRequest(page, size)));
        } else {
            List<String> organisations = getUserOrganisations(username);
            return DtoMapper.fromProcessInstances(processInstanceRepository.findProcessInstanceByRoleAndEmployerIn(role, organisations, PageRequest.of(page, size)));
        }
    }


    public List<ProcessInstanceDto> findProcessInstanceByRoleAndStates(String role, Integer page, Integer size) {
        String username = getAuth().getName();
        LOG.info("user '{}' finding process instances for role: '{}' , states: {}, page: '{}', size: '{}'", username, role.toString(), page, size);
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));
        return DtoMapper.fromProcessInstances(processInstanceRepository.findProcessInstanceUnnassignedByRoleAndStates(role,Arrays.asList(BPA_CRM_STATES) , PageRequest.of(page, size)));

    }

    public Integer countProcessInstanceByRole(String role) {
        String username = getAuth().getName();
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));
        LOG.info("User a ['{}'] counting process instances for role: ['{}'] ", username, role);
        return inboxDao.countProcessInstanceByRole(role);
    }
    
    public Integer countProcessInstanceByRoleAndBusinessUnitVerify(String role) {
        String username = getAuth().getName();
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));

        UserSummaryDto userSummaryDto = userAuthClient.getUserInfo(username);

        LOG.info("User a ['{}'] counting process instances for role: ['{}'] ", username, role);
        return inboxDao.countProcessInstanceByRoleAndEmployerIn(role,userSummaryDto.getAssignedOrganisations());
    }

    public Integer countProcessInstanceByRoleAndEmployerIn(String role) {
        String username = getAuth().getName();
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));

        UserSummaryDto userSummaryDto = userAuthClient.getUserInfo(username);

        List<String> allOrgs = new ArrayList<>();
        allOrgs.add(userSummaryDto.getOrganisation());
        allOrgs.addAll(userSummaryDto.getAssignedOrganisations());

        LOG.debug("User a ['{}'] counting process instances for role: ['{}'] and employer in ['{}'] ", username, role, allOrgs);
        return inboxDao.countProcessInstanceByRoleAndEmployerIn(role, allOrgs);
    }


    public List<ProcessInstanceDto> findAllProcessInstanceByRole(String role, Integer page, Integer size) {
        String username = getAuth().getName();
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));

        if (processUser.getInternalUser()) {
            return DtoMapper.fromProcessInstances(processInstanceRepository.findAllProcessInstanceByRole(role, new QPageRequest(page, size)));
        } else {
            List<String> organisations = getUserOrganisations(username);
            return DtoMapper.fromProcessInstances(processInstanceRepository.findAllProcessInstanceByRoleAndEmployerIn(role, organisations, new QPageRequest(page, size)));
        }
    }

    public List<ProcessInstanceDto> findProcessInstanceByUser(String userName, Integer page, Integer size) {
        ProcessUser processUser = processUserRepository.getByName(userName);
        Assert.notNull(processUser, String.format("Invalid user [%s]", userName));

        return processInstanceDao.findProcessInstanceByUser(processUser.getName());
    }

    public ProcessInstanceDto findProcessInstanceByKey(String businessKey) {
        return DtoMapper.fromProcessInstance(processInstanceRepository.getInstance(businessKey));
    }

    public List<ActivityDto> findAllActivity(Integer page, Integer size) {
        return DtoMapper.fromActivities(activityRepository.findAll(new QPageRequest(page, size)).getContent());
    }

    public List<ActivityDto> findActivityByBusinessKey(String businessKey, Integer page, Integer size) {
        return DtoMapper.fromActivities(activityRepository.findActivityByBusinessKey(businessKey, new QPageRequest(page, size)));
    }

    public List<ProcessInstanceDto> findProcessInstanceByNode(String node) {
        String username = getAuth().getName();
        ProcessUser processUser = processUserRepository.getByName(username);
        if (processUser.getInternalUser()) {
            return DtoMapper.fromProcessInstances(processInstanceRepository.findProcessInstanceByNode(node));
        } else {
            List<String> organisations = getUserOrganisations(username);
            return DtoMapper.fromProcessInstances(processInstanceRepository.findProcessInstanceByNodeAndEmployerIn(node, organisations));
        }
    }

    public List<ProcessInstanceDto> findProcessInstanceByFilter(SearchFilterDto filterDto, Integer page, Integer size) {

        LOG.debug("searching using {}", filterDto.toString());

        //--  paging
        Pageable pageable = new QPageRequest(page, size);

        //-- requesting user details
        UserSummaryDto requestor = userAuthClient.getUserInfo(getAuth().getName());

        //-- user details
        UserSummaryDto user = userAuthClient.getUserInfo(filterDto.getUsername());
        if (user == null || user.getGroups().isEmpty()) {
            return new ArrayList<>();
        }

        //-- the filter user and requesting user have to be in the same organisation
        if (!requestor.getOrganisation().equalsIgnoreCase(user.getOrganisation())) {
            return new ArrayList<>();
        }

        //-- get user organisations
        List<String> organisations = getUserOrganisations(user.getUserName());
        LOG.debug("organisations count =  {}", organisations.size());

        //-- get user roles
        List<String> roles = user.getGroups();
        LOG.debug("roles count = {}", roles.size());
        for (String role : roles) {
            LOG.debug("role {}", role);
        }

        //-- short circuit if user does not have roles
        if (roles.isEmpty()) {
            return new ArrayList<>();
        }
        ProcessUser processUser = processUserRepository.getByName(filterDto.getUsername());
        LOG.debug("processUser{}", processUser.toString());

        //-- results
        List<ProcessInstance> instances = new ArrayList<>();

        //-- get by filter
        switch (filterDto.getFilterType()) {
            case DATE_RANGE:
                LocalDateTime from = (filterDto.getFromDate() == null ? LocalDateTime.now() : LocalDateTime.from(filterDto.getFromDate().toInstant()));
                LocalDateTime to = (filterDto.getToDate() == null ? LocalDateTime.now() : LocalDateTime.from(filterDto.getToDate().toInstant())).plusDays(1);
                LOG.debug("FROM DATE {}", from);
                LOG.debug("TO DATE {}", to);
                if (processUser.getInternalUser()) {
                    instances = processInstanceRepository.findProcessInstanceByCreatedDateBetweenAndRoleInOnly(from, to, roles, pageable);
                } else {
                    instances = processInstanceRepository.findProcessInstanceByCreatedDateBetweenAndRoleInAndEmployerIn(from, to, roles, organisations, pageable);
                }
                LOG.debug("Number of cases found {}", instances.size());
                break;
            case ROLE:
                //-- make sure user has roles they claim to have
                List<String> _roles = new ArrayList<>();
                for (String role : filterDto.getRoles()) {
                    if (roles.contains(role)) {
                        _roles.add(role);
                    }
                }
                if (!_roles.isEmpty()) {
                    if (processUser.getInternalUser())
                        instances = processInstanceRepository.findProcessInstanceByRoleInOnly(_roles, pageable);
                    else
                        instances = processInstanceRepository.findProcessInstanceByRoleInAndEmployerIn(_roles, organisations, pageable);
                }
                break;
            case BUSINESS_KEY:
                if (processUser.getInternalUser())
                    instances = processInstanceRepository.findProcessInstanceByBusinessKeyAndRoleInOnly(filterDto.getBusinessKey(), roles, pageable);
                else {
                    instances = processInstanceRepository.findProcessInstanceByBusinessKeyAndRoleInAndEmployerIn(filterDto.getBusinessKey(), roles, organisations, pageable);
                }
                break;
            case USERNAME:
                instances = processInstanceRepository.findProcessInstanceByUser(processUser, pageable);
                break;
            default:
                instances = processInstanceRepository.findProcessInstanceByUser(processUser, pageable);
                break;
        }

        return DtoMapper.fromProcessInstances(instances);
    }

    public List<ProcessInstanceDto> findProcessInstanceByDateBetweenAndEmployer(Date from, Date to, Integer page, Integer size) {
        String username = getAuth().getName();
        LOG.info("user '{}' finding process instances for dates from: '{}' to: '{}' page: '{}', size: '{}'", username, from, to, page, size);
        ProcessUser processUser = processUserRepository.getByName(username);
        Assert.notNull(processUser, String.format("Invalid user [%s]", username));

        LocalDateTime fromDate = (from == null ? LocalDateTime.now() : LocalDateTime.from(from.toInstant()));
        LocalDateTime toDate = (to == null ? LocalDateTime.now() : LocalDateTime.from(to.toInstant()).plusDays(1));

        LOG.debug("FROM DATE {}", fromDate);
        LOG.debug("TO DATE {}", toDate);

        List<String> organisations = getUserOrganisations(username);
        LOG.debug("Organisations {}" + organisations);

        List<ProcessInstance> processInstanceList = processInstanceRepository.findProcessInstanceByCreatedDateBetweenAndEmployerInOnly(fromDate, toDate, organisations, new QPageRequest(page, size));

        return DtoMapper.fromProcessInstances(processInstanceList);
    }

    private List<String> getUserOrganisations(String username) {
        List<String> organisations = new ArrayList<>();

        UserSummaryDto userSummaryDto = userAuthClient.getUserInfo(username);

        if (userSummaryDto == null) {
            LOG.warn("failed to get user details for user {}", username);
            return organisations;
        }

        Set<String> _organisations = new HashSet<>();
        _organisations.add(userSummaryDto.getOrganisation());
        _organisations.addAll(userSummaryDto.getAssignedOrganisations());

        organisations.addAll(_organisations);

        return organisations;
    }

}
