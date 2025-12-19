package za.gov.dedect.workflow.dto.map;

import za.gov.dedect.workflow.domain.NodeTransition;
import za.gov.dedect.workflow.dto.NodeTransitionDto;

import java.util.ArrayList;
import java.util.List;

public class NodeTransitionDtoMapper {

    public static List<NodeTransitionDto> fromTransitionList(List<NodeTransition> transitions) {
        List<NodeTransitionDto> dtos = new ArrayList<>(transitions.size());
        for (NodeTransition transition : transitions) {
            dtos.add(fromTransition(transition));
        }
        return dtos;
    }

    public static NodeTransitionDto fromTransition(NodeTransition nt) {
        if(nt==null){
            return null;
        }
        NodeTransitionDto dto = new NodeTransitionDto(nt.getStartNode().getName(), nt.getState().getName(), nt.getTargetNode().getName());
        dto.setId(nt.getId());
        return dto;
    }

}
