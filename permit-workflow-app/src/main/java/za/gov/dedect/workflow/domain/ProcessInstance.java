package za.gov.dedect.workflow.domain;

import org.hibernate.annotations.Type;
import java.time.LocalDateTime;
import za.gov.dedect.workflow.domain.enums.ProcessStatus;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.dto.ProcessInstanceInboxTotalDto;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@SqlResultSetMappings({@SqlResultSetMapping(name = "ProcessInstanceInboxTotalMapping",
        classes = @ConstructorResult(
                targetClass = ProcessInstanceInboxTotalDto.class,
                columns = {
                        @ColumnResult(name = "CASE_TYPE",type = String.class),
                        @ColumnResult(name = "ROLE",type = String.class),
                        @ColumnResult(name = "TOTAL", type = BigDecimal.class)
                })),
        @SqlResultSetMapping(name = "ProcessInstanceMapping",
                classes = @ConstructorResult(
                        targetClass = ProcessInstanceDto.class,
                        columns = {
                                @ColumnResult(name = "BUSINESS_KEY",type = String.class)
                        }))
})
@NamedNativeQueries({@NamedNativeQuery(name = "ProcessInstance.getProcessInstanceInboxTotal", query = "select cs.CASE_TYPE AS CASE_TYPE, role.name AS ROLE,count(*) AS TOTAL from PROCESS_ENGINE.PE_PROCESS_INSTANCE pro  \n" +
        "        JOIN  PROCESS_ENGINE.PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID\n" +
        "        JOIN  PROCESS_ENGINE.PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID\n" +
        "        JOIN  PROCESS_ENGINE.PE_ROLE role on role.ID = node.PE_ROLE_ID\n" +
        "        JOIN  PENSION_CASE_MANAGEMENT.P_CASE cs on cs.CASE_REFERENCE = pro.BUSINESS_KEY\n" +
        "        where pro.PE_ASSIGNED_USER_ID IS NULL AND role.name =  ?1 \n" +
        "        GROUP BY cs.CASE_TYPE, role.name", resultSetMapping = "ProcessInstanceInboxTotalMapping"),
        @NamedNativeQuery(name = "ProcessInstance.getProcessInstanceInboxBpaTotal", query = "select cs.CASE_TYPE AS CASE_TYPE, role.name AS ROLE,count(*) AS TOTAL from PROCESS_ENGINE.PE_PROCESS_INSTANCE pro  \n" +
                "JOIN  PROCESS_ENGINE.PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID\n" +
                "JOIN  PROCESS_ENGINE.PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID\n" +
                "JOIN  PROCESS_ENGINE.PE_ROLE role on role.ID = node.PE_ROLE_ID \n" +
                "JOIN  PROCESS_ENGINE.PE_STATE state on state.ID = activity.PE_STATE_ID\n" +
                "JOIN  PENSION_CASE_MANAGEMENT.P_CASE cs on cs.CASE_REFERENCE = pro.BUSINESS_KEY\n" +
                "where pro.PE_ASSIGNED_USER_ID IS NULL AND cs.CASE_TYPE = ?1 and role.name = ?2 and state.NAME IN ?3 " +
                "GROUP BY cs.CASE_TYPE, role.name", resultSetMapping = "ProcessInstanceInboxTotalMapping")
        ,   @NamedNativeQuery(name = "ProcessInstance.getProcessInstanceByCaseType", query = "select pro.BUSINESS_KEY,activity.CREATED_DATE  from PROCESS_ENGINE.PE_PROCESS_INSTANCE pro  \n" +
        "        JOIN  PROCESS_ENGINE.PE_ACTIVITY activity on pro.PE_CURRENT_ACTIVITY_ID = activity.ID\n" +
        "        JOIN  PROCESS_ENGINE.PE_NODE node on node.ID = activity.PE_TARGET_NODE_ID\n" +
        "        JOIN  PROCESS_ENGINE.PE_ROLE role on role.ID = node.PE_ROLE_ID\n" +
        "        JOIN  PROCESS_ENGINE.PE_STATE state on state.ID = activity.PE_STATE_ID\n" +
        "        JOIN  PENSION_CASE_MANAGEMENT.P_CASE cs on cs.CASE_REFERENCE = pro.BUSINESS_KEY\n" +
        "        where pro.PE_ASSIGNED_USER_ID IS NULL AND role.name= ?1 and cs.CASE_TYPE = ?2 and state.NAME NOT IN ?3 and pro.deleted=0 order by activity.CREATED_DATE "
        , resultSetMapping = "ProcessInstanceMapping")})

@Entity
@Table(name = "pe_process_instance")
@Inheritance(strategy = InheritanceType.JOINED)
public class ProcessInstance extends AbstractAuditableEntity {

    @NotNull
    @Column(name = "business_key", nullable = false, unique = true)
    private String businessKey;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProcessStatus status = ProcessStatus.Running;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "pe_node_group_id", nullable = false)
    private NodeGroup group;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pe_current_activity_id", nullable = true)
    private Activity currentActivity;

    @OneToMany(mappedBy = "processInstance", fetch = FetchType.EAGER)
    @OrderBy("createdDate desc")
    private List<Activity> history = new ArrayList<>();

    @OneToMany(mappedBy = "parent", fetch = FetchType.EAGER)
    private List<ProcessInstance> children = new ArrayList<>();

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pe_parent_id", nullable = true)
    private ProcessInstance parent;

    @ManyToOne
    @JoinColumn(name = "pe_assigned_user_id")
    private ProcessUser assignedUser;

    @Type(type = "java.time.LocalDateTime")
    @Column(name = "assigned_date")
    private LocalDateTime assignedDate;

    @NotNull
    @Column(name = "employer", nullable = false, updatable = false)
    private String employer;

    @NotNull
    @Column(name = "deleted", nullable = false)
    private Boolean deleted = Boolean.FALSE;

    @NotNull
    private Integer priority = 0;

    ProcessInstance() {
        super();
    }

    public ProcessInstance(String employer, String businessKey, NodeGroup group) {
        this.employer = employer;
        this.businessKey = businessKey;
        this.group = group;
    }

    public NodeGroup getGroup() {
        return group;
    }

    public void setGroup(NodeGroup group) {
        this.group = group;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public Activity getCurrentActivity() {
        return currentActivity;
    }

    public void setCurrentActivity(Activity newActivity) {
        if(getCurrentActivity()!=null){
            addActivity(getCurrentActivity());
        }
        this.currentActivity = newActivity;
    }

    public List<Activity> getHistory() {
        return history;
    }

    public void addActivity(Activity activity){
        history.add(activity);
    }

    public void removeActivity(Activity activity){
        history.remove(activity);
    }

    public ProcessUser getAssignedUser() {
        return assignedUser;
    }

    public void setAssignedUser(ProcessUser assignedUser) {
        this.assignedUser = assignedUser;
    }

    public LocalDateTime getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(LocalDateTime assignedDate) {
        this.assignedDate = assignedDate;
    }

    public String getEmployer() {
        return employer;
    }

    public void setEmployer(String employer) {
        this.employer = employer;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public ProcessStatus getStatus() {
        return status;
    }

    public void setStatus(ProcessStatus status) {
        this.status = status;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 23 * hash + Objects.hashCode(this.businessKey);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final ProcessInstance other = (ProcessInstance) obj;
        if (!Objects.equals(this.businessKey, other.businessKey)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "ProcessInstance{" +
                "businessKey='" + businessKey + '\'' +
                ", group=" + group +
                ", deleted=" + deleted +
                ", employer='" + employer + '\'' +
                '}';
    }

    public List<ProcessInstance> getChildren() {
        return children;
    }

    public void setChildren(List<ProcessInstance> children) {
        this.children = children;
    }

    public ProcessInstance getParent() {
        return parent;
    }

    public void setParent(ProcessInstance parent) {
        this.parent = parent;
    }

}
