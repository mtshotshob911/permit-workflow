package za.gov.dedect.workflow.dao;


import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.ProcessInstance;
import za.gov.dedect.workflow.domain.ProcessUser;
import za.gov.dedect.workflow.domain.enums.ProcessStatus;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.dto.ProcessInstanceInboxTotalDto;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ProcessInstanceRepository extends PagingAndSortingRepository<ProcessInstance, Long> {

    @Query("select ni from ProcessInstance ni where ni.businessKey = ?1")
    ProcessInstance getInstance(String businessKey);

    @Query("select ni from ProcessInstance ni where ni.id = ?1")
    ProcessInstance getInstance(Long processInstanceId);
    
    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name = ?1 and ni.assignedUser is null and ni.deleted=false order by ni.currentActivity.createdDate")
    List<ProcessInstance> findProcessInstanceUnnassignedByRole(String nodeName, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name = ?1 and ni.currentActivity.state.name IN ?2 and ni.assignedUser is null and ni.deleted=false order by ni.currentActivity.createdDate")
    List<ProcessInstance> findProcessInstanceUnnassignedByRoleAndStates(String roleName, Collection<String> states, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name = ?1 and ni.deleted=false")
    List<ProcessInstance> findAllProcessInstanceByRole(String nodeName, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode = ?1 and ni.status = ?2 and ni.assignedDate < ?3 and ni.assignedUser is not null and ni.assignedDate is not null")
    List<ProcessInstance> findByNodeStatusAndAssignedDate(Node node, ProcessStatus status, LocalDateTime assignedDate);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name = ?1 and ni.employer in ?2 and ni.assignedUser is null and ni.deleted=false order by ni.currentActivity.createdDate")
    List<ProcessInstance> findProcessInstanceByRoleAndEmployerIn(String role, List<String> employers, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name = ?1 and ni.employer in ?2 and ni.deleted=false")
    List<ProcessInstance> findAllProcessInstanceByRoleAndEmployerIn(String role, List<String> employers, Pageable pageable);

    @Query(value = "select count(1) from PE_PROCESS_INSTANCE pro \n" +
            "JOIN PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID\n" +
            "JOIN PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID\n" +
            "JOIN PE_ROLE role on role.ID = node.PE_ROLE_ID \n" +
            "where role.NAME = ?1 and PRO.PE_ASSIGNED_USER_ID IS NULL", nativeQuery = true )
    Integer countAllProcessInstanceByRole(String role);
    
    @Query(value = "select count(1) from PE_PROCESS_INSTANCE pro \n" +
            "JOIN PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID\n" +
            "JOIN PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID\n" +
            "JOIN PE_ROLE role on role.ID = node.PE_ROLE_ID \n" +
            "where role.NAME = ?1 and PRO.employer in ?2 and PRO.PE_ASSIGNED_USER_ID IS NULL", nativeQuery = true )
    Integer countAllProcessInstanceByRoleAndEmployerIn(String role, List<String> employers);

    @Query("select ni from ProcessInstance ni where ni.assignedUser = ?1 and ni.deleted=false order by ni.priority desc, ni.createdDate asc NULLS LAST")
    List<ProcessInstance> findProcessInstanceByUser(ProcessUser processUser, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.name = ?1 and ni.deleted=false order by ni.priority desc, ni.createdDate asc NULLS LAST")
    List<ProcessInstance> findProcessInstanceByNode(String node);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.name = ?1 and ni.employer in ?2 and ni.deleted=false order by ni.priority desc, ni.createdDate asc NULLS LAST")
    List<ProcessInstance> findProcessInstanceByNodeAndEmployerIn(String node, List<String> employers);

    @Query("select ni from ProcessInstance ni where ni.businessKey = ?1 and ni.currentActivity.targetNode.role.name in ?2 and ni.employer in ?3 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByBusinessKeyAndRoleInAndEmployerIn(String businessKey, List<String> roles, List<String> employers, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.businessKey = ?1 and ni.currentActivity.targetNode.role.name in ?2 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByBusinessKeyAndRoleInOnly(String businessKey, List<String> roles, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name in ?1 and ni.employer in ?2 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByRoleInAndEmployerIn(List<String> roles, List<String> employers, Pageable pageable);

    @Query("select ni from ProcessInstance ni where ni.currentActivity.targetNode.role.name in ?1 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByRoleInOnly(List<String> roles, Pageable pageable);

    @Query("select ni from ProcessInstance ni where (ni.createdDate between ?1 and ?2) and ni.currentActivity.targetNode.role.name in ?3 and ni.employer in ?4 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByCreatedDateBetweenAndRoleInAndEmployerIn(LocalDateTime from, LocalDateTime to, List<String> roles, List<String> employer, Pageable pageable);

    @Query("select ni from ProcessInstance ni where (ni.createdDate between ?1 and ?2) and ni.currentActivity.targetNode.role.name in ?3 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByCreatedDateBetweenAndRoleInOnly(LocalDateTime from, LocalDateTime to, List<String> roles, Pageable pageable);

    @Query("select ni from ProcessInstance ni where (ni.assignedDate between ?1 and ?2) and ni.employer in ?3 and ni.deleted=false order by ni.priority desc, ni.assignedUser asc NULLS FIRST")
    List<ProcessInstance> findProcessInstanceByCreatedDateBetweenAndEmployerInOnly(LocalDateTime from, LocalDateTime to, List<String> employer, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("update ProcessInstance p set p.deleted=true where p.businessKey = ?1")
    void deleteInstance(String businessKey);

   @Query(nativeQuery = true)
    List<ProcessInstanceInboxTotalDto> getProcessInstanceInboxTotal(String role);

    @Query(nativeQuery = true)
    List<ProcessInstanceInboxTotalDto> getProcessInstanceInboxBpaTotal(String caseType, String role,List<String> states);
    @Query(nativeQuery = true)
    List<ProcessInstanceDto> getProcessInstanceByCaseType(String caseType, String role,List<String> states, Pageable pageable);


}
