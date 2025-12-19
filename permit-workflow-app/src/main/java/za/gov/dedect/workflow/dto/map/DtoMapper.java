package za.gov.dedect.workflow.dto.map;

import za.gov.dedect.workflow.domain.*;
import za.gov.dedect.workflow.dto.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DtoMapper {

    public static ProcessRoleDto fromProcessRole(ProcessRole role) {
        if (role == null) {
            return null;
        }
        ProcessRoleDto dto = new ProcessRoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        return dto;
    }

    public static List<ProcessRoleDto> fromProcessRoles(List<ProcessRole> roles) {
        List<ProcessRoleDto> roledtos = new ArrayList<>();

        for (ProcessRole role : roles) {
            roledtos.add(fromProcessRole(role));
        }

        return roledtos;
    }

    public static ProcessUserDto fromProcessUser(ProcessUser user) {
        if (user == null) {
            return null;
        }
        ProcessUserDto dto = new ProcessUserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmployer(user.getEmployer());
        dto.setInternalUser(user.getInternalUser());
        return dto;
    }

    public static List<ProcessUserDto> fromProcessUsers(List<ProcessUser> users) {
        List<ProcessUserDto> userDtos = new ArrayList<>();

        for (ProcessUser user : users) {
            userDtos.add(fromProcessUser(user));
        }

        return userDtos;
    }

    public static NodeGroup toNodeGroup(NodeGroupDto dto) {
        if (dto == null) {
            return null;
        }
        return new NodeGroup(dto.getId(), dto.getName(), dto.getDescription());
    }

    public static NodeGroupDto fromNodeGroup(NodeGroup nodeGroup) {
        if (nodeGroup == null) {
            return null;
        }

        NodeGroupDto dto = new NodeGroupDto();
        dto.setId(nodeGroup.getId());
        dto.setName(nodeGroup.getName());
        dto.setDescription(nodeGroup.getDescription());

        return dto;
    }

    public static List<NodeGroupDto> fromNodeGroups(List<NodeGroup> nodeGroups) {
        List<NodeGroupDto> dtos = new ArrayList<>();

        for (NodeGroup group : nodeGroups) {
            dtos.add(fromNodeGroup(group));
        }

        return dtos;
    }


    public static NodeDto fromNode(Node node) {
        if (node == null) {
            return null;
        }
        return new NodeDto(node.getId(), node.getRole().getName(), node.getName(), node.getDescription(), node.getGroup().getName());
    }

    public static List<NodeDto> fromNodes(List<Node> nodes) {
        List<NodeDto> lst = new ArrayList<>();
        for (Node n : nodes) {
            lst.add(fromNode(n));
        }
        return lst;
    }

    public static Node toNode(NodeDto dto) {
        if (dto == null) {
            return null;
        }
        Node node = new Node(dto.getName(), dto.getDescription());
        node.setRole(new ProcessRole(dto.getRole()));
        return node;
    }

    public static List<Node> toNode(List<NodeDto> dtos) {
        List<Node> lst = new ArrayList<>();
        for (NodeDto n : dtos) {
            lst.add(toNode(n));
        }
        return lst;
    }

    public static ProcessInstanceDto fromProcessInstance(ProcessInstance instance) {
        if (instance == null) {
            return null;
        }
        final Activity currentActivity = instance.getCurrentActivity();
        final String currentNodeName = currentActivity.getTargetNode().getName();
        String currentState = "";
        if(currentActivity.getState() != null) {
            currentState = currentActivity.getState().getName();
        } else {
            currentState = "IN GPAA PROCESSING";
        }

        ProcessInstanceDto dto = new ProcessInstanceDto(instance.getEmployer(), instance.getBusinessKey(), instance.getGroup().getName(), currentNodeName, currentState, currentActivity.getCreatedBy().get(), Date.from(currentActivity.getCreatedDate().get().atZone(ZoneId.systemDefault()).toInstant()), instance.getDeleted(), instance.getPriority());
        dto.setProcessStatus(instance.getStatus().name());
        if(instance.getParent()!=null){
            dto.setParent(instance.getParent().getBusinessKey());
        }

        for(ProcessInstance child: instance.getChildren()){
            dto.getChildren().add(child.getBusinessKey());
        }

        if (instance.getAssignedUser() != null) {
            dto.setAssignedUser(instance.getAssignedUser().getName());
            if(instance.getAssignedDate() != null){
                dto.setAssignedDate(Date.from(instance.getAssignedDate().atZone(ZoneId.systemDefault()).toInstant()));
            }
            else{
            	dto.setAssignedDate(Date.from(ZonedDateTime.now(ZoneId.of("UTC+2")).toInstant()));
            }
        }

        return dto;
    }

    public static List<ProcessInstanceDto> fromProcessInstances(List<ProcessInstance> instances) {
        List<ProcessInstanceDto> dtos = new ArrayList<>();
        for (ProcessInstance one : instances) {
            dtos.add(fromProcessInstance(one));
        }
        return dtos;
    }

    public static ActivityDto fromActivity(Activity act) {
        if (act == null) {
            return null;
        }

        //These 4 can be null, for the first node or last Node in a group/process.

        String startNodeName = "";
        String targetNodeName = "";
        String targetNodeDescription = "";
        String stateName = "";
        String stateDescription = "";

        if (act.getStartNode() != null) {
            startNodeName = act.getStartNode().getName();
        }
        if (act.getTargetNode() != null) {
            targetNodeName = act.getTargetNode().getName();
            targetNodeDescription = act.getTargetNode().getDescription();
        }

        if (act.getState() != null) {
            stateName = act.getState().getName();
            stateDescription = act.getState().getDescription();
        }

        return new ActivityDto(act.getProcessInstance().getBusinessKey(), startNodeName, stateName, stateDescription, targetNodeName, targetNodeDescription, act.getLastModifiedBy().get(), Date.from(act.getLastModifiedDate().get().atZone(ZoneId.systemDefault()).toInstant()),act.getId());
    }

    public static List<ActivityDto> fromActivities(List<Activity> acts) {
        List<ActivityDto> dtos = new ArrayList<>();
        for (Activity act : acts) {
            dtos.add(fromActivity(act));
        }
        return dtos;
    }

}
