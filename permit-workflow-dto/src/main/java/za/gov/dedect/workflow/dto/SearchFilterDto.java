package za.gov.dedect.workflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wordnik.swagger.annotations.ApiModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApiModel
@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchFilterDto {

    private SearchFilterType filterType;
    private String username;
    private List<String> roles = new ArrayList<>();
    private String businessKey;
    private Date fromDate;
    private Date toDate;

    public SearchFilterDto() {}

    public SearchFilterDto(SearchFilterType filterType, String username, List<String> roles, String businessKey, Date fromDate, Date toDate) {
        this.filterType = filterType;
        this.username = username;
        this.roles = roles;
        this.businessKey = businessKey;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public SearchFilterType getFilterType() {
        return filterType;
    }

    public void setFilterType(SearchFilterType filterType) {
        this.filterType = filterType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public Date getFromDate() {
        return fromDate;
    }

    public void setFromDate(Date fromDate) {
        this.fromDate = fromDate;
    }

    public Date getToDate() {
        return toDate;
    }

    public void setToDate(Date toDate) {
        this.toDate = toDate;
    }

    @Override
    public String toString() {
        return "SearchFilterDto{" +
                "filterType='" + filterType + '\'' +
                ", username='" + username + '\'' +
                ", roles=" + roles +
                ", businessKey='" + businessKey + '\'' +
                ", fromDate=" + fromDate +
                ", toDate=" + toDate +
                '}';
    }

}
