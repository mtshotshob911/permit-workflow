package za.gov.dedect.workflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wordnik.swagger.annotations.ApiModel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Created by lesley on 2017/05/03.
 */
@ApiModel
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessInstanceInboxTotalDto implements Serializable{


    private String caseType;
    private String employer;
    private String role;
    private BigDecimal totalCount;
    private BigDecimal bpaTotal;

    public ProcessInstanceInboxTotalDto(){

    }

    public ProcessInstanceInboxTotalDto(String caseType, String role, BigDecimal totalCount){
        this.caseType = caseType;
        this.role = role;
        this.totalCount = totalCount;
    }


    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getEmployer() {
        return employer;
    }

    public void setEmployer(String employer) {
        this.employer = employer;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }


    public BigDecimal getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(BigDecimal totalCount) {
        this.totalCount = totalCount;
    }

    public BigDecimal getBpaTotal() {
        return bpaTotal;
    }

    public void setBpaTotal(BigDecimal bpaTotal) {
        this.bpaTotal = bpaTotal;
    }
}
