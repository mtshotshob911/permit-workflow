package za.gov.dedect.workflow.dto.map;

import za.gov.gpaa.ldap.service.dto.UserSummaryDto;
import za.gov.dedect.workflow.domain.ProcessInstance;
import za.gov.dedect.workflow.dto.ProcessEventDto;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;

public class ProcessEventDtoMapper {


    public static ProcessEventDto toEventDto(ProcessInstance processInstance, UserSummaryDto userSummaryDto) {
        return toEventDto(processInstance, userSummaryDto, null);
    }

    public static ProcessEventDto toEventDto(ProcessInstance processInstance, UserSummaryDto userSummaryDto, String state) {

        final ProcessEventDto event = new ProcessEventDto();

        if(state == null) {
            state = processInstance.getCurrentActivity() != null ? (processInstance.getCurrentActivity().getState() != null ? processInstance.getCurrentActivity().getState().getName() : "EMPTY_STATE") : "EMPTY_STATE";
        }
        event.setState(state);

        String node = processInstance.getCurrentActivity() != null ? (processInstance.getCurrentActivity().getTargetNode() != null ? processInstance.getCurrentActivity().getTargetNode().getName() : "EMPTY_NODE") : "EMPTY_NODE";
        event.setNode(node);

        event.setUser(userSummaryDto.getUserName());
        event.setCivpenUserId(userSummaryDto.getCivpenUserId());
        event.setProcessGroup(processInstance.getGroup().getName());
        event.setBusinessKey(processInstance.getBusinessKey());
        event.setParentBusinessKey(processInstance.getParent() != null ? processInstance.getParent().getBusinessKey() : "");
        event.setEmployer(processInstance.getEmployer());
        event.setNode(processInstance.getCurrentActivity() != null ? (processInstance.getCurrentActivity().getTargetNode() != null ? processInstance.getCurrentActivity().getTargetNode().getName() : "") : "");
        event.setEventDate(Date.from(processInstance.getCreatedDate().get().atZone(ZoneId.systemDefault()).toInstant()));
        event.setRole(processInstance.getCurrentActivity() != null ? (processInstance.getCurrentActivity().getStartNode() != null ? processInstance.getCurrentActivity().getStartNode().getRole().getName() : "") : "");

        return event;
    }

}
