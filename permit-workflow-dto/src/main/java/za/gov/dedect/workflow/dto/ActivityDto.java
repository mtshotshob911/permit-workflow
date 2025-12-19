
package za.gov.dedect.workflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wordnik.swagger.annotations.ApiModel;
import com.wordnik.swagger.annotations.ApiModelProperty;

import java.util.Date;

@ApiModel
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityDto {

    @ApiModelProperty(value = "businessKey", required = true)
    private String businessKey;

    private String startNodeName;

    @ApiModelProperty(value = "state", required = true)
    private String state;

    private String stateDescription;
    
    private Long activityID; 
    
    private String targetNodeDescription;

    @ApiModelProperty(value = "targetNode", required = true)
    private String targetNode;

    private String lastActivityBy;

    private Date lastActivityDate;

    public ActivityDto() {
    }

    public ActivityDto(String businessKey, String startNodeName, String state, String stateDescription, String targetNode, String targetNodeDescription, String lastActivityBy, Date lastActivityDate, long activityID) {
        this.businessKey = businessKey;
        this.startNodeName = startNodeName;
        this.state = state;
        this.stateDescription = stateDescription;
        this.targetNode = targetNode;
        this.targetNodeDescription = targetNodeDescription;
        this.lastActivityBy = lastActivityBy;
        this.lastActivityDate = lastActivityDate;
        this.activityID = activityID;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public String getStartNodeName() {
        return startNodeName;
    }

    public void setStartNodeName(String startNodeName) {
        this.startNodeName = startNodeName;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getStateDescription() {
        return stateDescription;
    }

    public void setStateDescription(String stateDescription) {
        this.stateDescription = stateDescription;
    }

    public String getTargetNodeDescription() {
        return targetNodeDescription;
    }

    public void setTargetNodeDescription(String targetNodeDescription) {
        this.targetNodeDescription = targetNodeDescription;
    }

    public String getTargetNode() {
        return targetNode;
    }

    public void setTargetNode(String targetNode) {
        this.targetNode = targetNode;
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

	public Long getActivityID() {
		return activityID;
	}

	public void setActivityID(Long activityID) {
		this.activityID = activityID;
	}

}
