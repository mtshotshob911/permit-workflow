package za.gov.dedect.workflow.dao;

import za.gov.dedect.workflow.dto.ProcessInstanceDto;

import java.util.List;

public interface ProcessInstanceDao {
    List<ProcessInstanceDto> findProcessInstanceByUser(String UserName);
}
