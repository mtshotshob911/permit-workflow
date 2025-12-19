package za.gov.dedect.workflow.dao;

import za.gov.dedect.workflow.dto.ProcessInstanceInboxTotalDto;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

;

public interface InboxDao extends Serializable{

    Integer countProcessInstanceByRole(String role);
    Integer countProcessInstanceByRoleAndEmployerIn(String role, Collection<String> employers);
    List<ProcessInstanceInboxTotalDto>  getProcessInstanceInboxTotal(String role);
    List<ProcessInstanceInboxTotalDto> getProcessInstanceInboxBpaTotal(String caseType, String role, Collection<String> bpaStates);

}
