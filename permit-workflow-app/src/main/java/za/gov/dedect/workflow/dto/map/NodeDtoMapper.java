package za.gov.dedect.workflow.dto.map;

import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.dto.NodeDto;

import java.util.ArrayList;
import java.util.List;

public class NodeDtoMapper {

    public static Node toNode(NodeDto nodeDto) {
        if(nodeDto == null) {
            return null;
        }
        return new Node(nodeDto.getName(), nodeDto.getDescription());
    }

    public static NodeDto fromNode(Node node) {
        if(node == null) {
            return null;
        }

        NodeDto dto = new NodeDto();
        dto.setId(node.getId());
        dto.setRole(node.getRole().getName());
        dto.setName(node.getName());
        dto.setDescription(node.getDescription());

        return dto;
    }

    public static List<NodeDto> fromNodes(List<Node> nodes) {
        List<NodeDto> dtos = new ArrayList<>();

        for (Node node : nodes) {
            dtos.add(fromNode(node));
        }

        return dtos;
    }

}
