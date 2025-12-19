package za.gov.dedect.workflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.NodeGroup;
import za.gov.dedect.workflow.dto.NodeDto;
import za.gov.dedect.workflow.dto.NodeGroupDto;
import za.gov.dedect.workflow.dto.StateDto;
import za.gov.dedect.workflow.dto.map.DtoMapper;
import za.gov.dedect.workflow.dto.map.StateDtoMapper;

import java.util.List;
import java.util.Optional;

import org.springframework.data.querydsl.QPageRequest;
import org.springframework.transaction.annotation.Transactional;
import za.gov.dedect.workflow.dao.NodeGroupRepository;
import za.gov.dedect.workflow.dao.NodeRepository;
import za.gov.dedect.workflow.dao.NodeTransitionRepository;
import za.gov.dedect.workflow.dao.ProcessRoleRepository;
import za.gov.dedect.workflow.domain.ProcessRole;
import za.gov.dedect.workflow.domain.enums.FlowType;

@Service
public class StaticDataAdministrationService {

    @Autowired
    private NodeGroupRepository nodeGroupRepository;

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    NodeTransitionRepository nodeTransitionRepository;

    @Autowired
    ProcessRoleRepository processRoleRepository;

    //-- nodegroups
    public List<NodeGroupDto> listNodeGroups(int page, int size) {
        return DtoMapper.fromNodeGroups(nodeGroupRepository.findAll(new QPageRequest(page,size)).getContent());
    }

    public NodeGroupDto findNodeGroupByName(String name) {
        return DtoMapper.fromNodeGroup(nodeGroupRepository.getByName(name));
    }

    @Transactional
    public NodeGroupDto createNodeGroup(String name, String descrition) {
        Assert.hasText(name, String.format("Name cannot be blank"));
        NodeGroup ng = new NodeGroup(name, descrition);
        Assert.hasText(ng.getName(), String.format("Name cannot be blank"));
        return DtoMapper.fromNodeGroup(nodeGroupRepository.save(ng));
    }

    @Transactional
    public NodeDto saveNodeGroupFirstNode(String groupName, String nodeName) {
        Assert.hasText(groupName, String.format("Name cannot be blank"));
        NodeGroup group = nodeGroupRepository.getByName(groupName);
        group.setStartNode(nodeRepository.findByName(nodeName));
        nodeGroupRepository.save(group);
        return DtoMapper.fromNode(nodeRepository.findByName(nodeName));
    }

    @Transactional
    public NodeGroupDto updateNodeGroupDescription(NodeGroupDto dto) {
        NodeGroup ng = nodeGroupRepository.getByName(dto.getName());
        ng.setDescription(dto.getDescription());
        Assert.hasText(ng.getName(), String.format("Name cannot be blank"));
        return DtoMapper.fromNodeGroup(nodeGroupRepository.save(ng));
    }
    @Transactional
    public void deleteNodeGroup(String nodeGroupName) {
        nodeGroupRepository.delete(nodeGroupRepository.getByName(nodeGroupName));
    }

    //-- nodes
    public List<NodeDto> findAllNodes(Integer page, Integer size) {
        return DtoMapper.fromNodes((List<Node>) nodeRepository.findAll(new QPageRequest(page, size)).getContent());
    }

    public List<NodeDto> listNodesByGroup(String nodegroup, Integer page, Integer size) {
        return DtoMapper.fromNodes(findNodesByGroupName(nodegroup, page, size));
    }

    private List<Node> findNodesByGroupName(String nodegroup, Integer page, Integer size) {
        return nodeRepository.findByGroupName(nodegroup, new QPageRequest(page, size));
    }

    public NodeDto findNodeByGroupAndNodeName(String nodegroup, String nodeName) {
        return DtoMapper.fromNode(nodeRepository.findByGroupAndNodeName(nodegroup, nodeName));
    }

    public NodeDto findNodeByName(String name) {
        return DtoMapper.fromNode(nodeRepository.findByName(name));
    }

    public NodeDto addNodeToGroup(String nodegroup, String roleName, String nodeName, String description) {
        return addNodeToGroup(nodegroup,roleName,nodeName,description,FlowType.Normal);
    }

    public NodeDto addNodeToGroup(String nodegroup, String roleName, String nodeName, String description,FlowType flowType) {
        ProcessRole role = processRoleRepository.getByName(roleName);
        NodeGroup ng = nodeGroupRepository.getByName(nodegroup);
        Node node = new Node(nodeName, description, role);

        Assert.notNull(ng, String.format("Group [%s] was not found.", ng.getName()));
        Assert.notNull(node, String.format("Node with name [%s] not found.",nodeName));
        Assert.notNull(role, String.format("Role with name [%s] not found.",roleName));
        Assert.notNull(node.getName(), String.format("Node name is null."));
        node.setGroup(ng);
        node.setFlowType(flowType);
        ng.addNode(node);
        nodeGroupRepository.save(ng);
        return DtoMapper.fromNode(node);
    }

    public NodeDto getNodeGroupFirstNode(String groupName) {
        return DtoMapper.fromNode(nodeGroupRepository.getByName(groupName).getStartNode());
    }

    public NodeDto updateNodeDescription(NodeDto dto) {
        Node node = nodeRepository.findByName(dto.getName());
        node.setDescription(dto.getDescription());
        Assert.notNull(node, "The node passed in is null");
        Assert.notNull(node.getGroup(), "The group for the node passed in is null");
        node = nodeRepository.save(node);

        return DtoMapper.fromNode(node);
    }

    public void deleteNode(String name) {
        Node node = nodeRepository.findByName(name);
        Assert.isTrue(nodeTransitionRepository.findTransitionsByNode(node.getName()).isEmpty(), String.format("Can't delete a node [%s] that is linked to transitions!", node.getName()));
        NodeGroup nodeGroup = nodeGroupRepository.findById(node.getGroup().getId()).get();
        nodeGroup.removeNode(node);
        nodeGroupRepository.save(nodeGroup);
        nodeRepository.delete(node);
    }

    public List<StateDto> getNodeStates(String node) {
        Node n = nodeRepository.findByName(node);
        Assert.notNull(n, String.format("node '%s' not found", node));
        return StateDtoMapper.fromStateList(n.getPossibleStates());
    }

    public Long countNodes() {
        return nodeRepository.count();
    }
}
