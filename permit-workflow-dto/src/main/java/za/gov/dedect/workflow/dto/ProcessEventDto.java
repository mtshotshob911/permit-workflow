package za.gov.dedect.workflow.dto;

import java.util.Date;

public class ProcessEventDto {

    private String eventType;
    private String processGroup;
    private String businessKey;
    private String parentBusinessKey;
    private String employer;
    private String node;
    private String state;
    private Date eventDate;
    private String role;
    private String user;
    private String civpenUserId;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getProcessGroup() {
        return processGroup;
    }

    public void setProcessGroup(String processGroup) {
        this.processGroup = processGroup;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public String getParentBusinessKey() {
        return parentBusinessKey;
    }

    public void setParentBusinessKey(String parentBusinessKey) {
        this.parentBusinessKey = parentBusinessKey;
    }

    public String getEmployer() {
        return employer;
    }

    public void setEmployer(String employer) {
        this.employer = employer;
    }

    public String getNode() {
        return node;
    }

    public void setNode(String node) {
        this.node = node;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public void setEventDate(Date eventDate) {
        this.eventDate = eventDate;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getCivpenUserId() {
        return civpenUserId;
    }

    public void setCivpenUserId(String civpenUserId) {
        this.civpenUserId = civpenUserId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ProcessEventDto that = (ProcessEventDto) o;

        if (!eventType.equals(that.eventType)) return false;
        if (!processGroup.equals(that.processGroup)) return false;
        if (!businessKey.equals(that.businessKey)) return false;
        if (!employer.equals(that.employer)) return false;
        if (!node.equals(that.node)) return false;
        if (state != null ? !state.equals(that.state) : that.state != null) return false;
        if (!eventDate.equals(that.eventDate)) return false;
        if (!role.equals(that.role)) return false;
        if (!user.equals(that.user)) return false;
        return !(civpenUserId != null ? !civpenUserId.equals(that.civpenUserId) : that.civpenUserId != null);

    }

    @Override
    public int hashCode() {
        int result = eventType.hashCode();
        result = 31 * result + processGroup.hashCode();
        result = 31 * result + businessKey.hashCode();
        result = 31 * result + employer.hashCode();
        result = 31 * result + node.hashCode();
        result = 31 * result + (state != null ? state.hashCode() : 0);
        result = 31 * result + eventDate.hashCode();
        result = 31 * result + role.hashCode();
        result = 31 * result + user.hashCode();
        result = 31 * result + (civpenUserId != null ? civpenUserId.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "ProcessEventDto{" +
                "eventType='" + eventType + '\'' +
                ", processGroup='" + processGroup + '\'' +
                ", businessKey='" + businessKey + '\'' +
                ", parentBusinessKey='" + parentBusinessKey + '\'' +
                ", employer='" + employer + '\'' +
                ", node='" + node + '\'' +
                ", state='" + state + '\'' +
                ", eventDate=" + eventDate +
                ", role='" + role + '\'' +
                ", user='" + user + '\'' +
                ", civpenUserId='" + civpenUserId + '\'' +
                '}';
    }

}
