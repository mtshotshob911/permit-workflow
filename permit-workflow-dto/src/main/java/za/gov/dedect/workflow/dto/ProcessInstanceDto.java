
package za.gov.dedect.workflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wordnik.swagger.annotations.ApiModel;
import com.wordnik.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApiModel
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessInstanceDto {

    @ApiModelProperty(value = "businessKey", required = true)
    private String businessKey;

    @ApiModelProperty(value = "group", required = true)
    private String group;

    @ApiModelProperty(value = "currentNode", required = true)
    private String currentNode;

    private String currentState;

    private String processStatus;

    private Long activityID;

    private Date assignedDate;

    private String assignedUser;

    @ApiModelProperty(value = "employer", required = true)
    private String employer;

    private String lastActivityBy;

    private Date lastActivityDate;

    private boolean deleted;

    private Integer priority;

    private String parent;

    private List<String> children  = new ArrayList<>();

    public ProcessInstanceDto() {
    }

    public ProcessInstanceDto(String businessKey) {
        this.businessKey = businessKey;
    }


    public ProcessInstanceDto(String employer, String businessKey, String group, String currentNode, String currentState, String lastActivityBy, Date lastActivityDate, boolean deleted, Integer priority) {
        this.employer = employer;
        this.businessKey = businessKey;
        this.group = group;
        this.currentNode = currentNode;
        this.currentState = currentState;
        this.lastActivityBy = lastActivityBy;
        this.lastActivityDate = lastActivityDate;
        this.deleted = deleted;
        this.priority = priority;
    }

    public String getParent() {
        return parent;
    }

    public void setParent(String parent) {
        this.parent = parent;
    }

    public List<String> getChildren() {
        return children;
    }

    public void setChildren(List<String> children) {
        this.children = children;
    }

    public String getProcessStatus() {
        return processStatus;
    }

    public void setProcessStatus(String processStatus) {
        this.processStatus = processStatus;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getCurrentNode() {
        return currentNode;
    }

    public void setCurrentNode(String currentNode) {
        this.currentNode = currentNode;
    }

    public String getCurrentState() {
        return currentState;
    }

    public void setCurrentState(String currentState) {
        this.currentState = currentState;
    }

    public String getLastActivityBy() {
        return lastActivityBy;
    }

    public void setLastActivityBy(String lastActivityBy) {
        this.lastActivityBy = lastActivityBy;
    }

    public Date getLastActivityDate() {
        return lastActivityDate;
    }

    public void setLastActivityDate(Date lastActivityDate) {
        this.lastActivityDate = lastActivityDate;
    }

    public Date getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(Date assignedDate) {
        this.assignedDate = assignedDate;
    }

    public String getAssignedUser() {
        return assignedUser;
    }

    public void setAssignedUser(String assignedUser) {
        this.assignedUser = assignedUser;
    }

    public String getEmployer() {
        return employer;
    }

    public void setEmployer(String employer) {
        this.employer = employer;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Integer getPriority() {
        return priority;
    }

    public Long getActivityID() {
        return activityID;
    }

    public void setActivityID(Long activityID) {
        this.activityID = activityID;
    }
}
