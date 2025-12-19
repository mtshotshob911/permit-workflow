package za.gov.dedect.workflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import za.gov.dedect.workflow.dao.NodeRepository;
import za.gov.dedect.workflow.dao.NodeTransitionRepository;
import za.gov.dedect.workflow.dao.StateRepository;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.NodeTransition;
import za.gov.dedect.workflow.domain.State;
import za.gov.dedect.workflow.domain.enums.FlowType;
import za.gov.dedect.workflow.dto.NodeTransitionDto;
import za.gov.dedect.workflow.dto.map.NodeTransitionDtoMapper;

import java.util.List;

@Service
public class NodeTransitionService {

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private NodeTransitionRepository transitionRepository;
    
    @Transactional
    public NodeTransitionDto add(String fromNodeName, String requireStateName, String toNodeName) {
        final Node fromNode = nodeRepository.findByName(fromNodeName);
        final State requiredState = stateRepository.getByName(requireStateName);
        final Node toNode = nodeRepository.findByName(toNodeName);
        
        Assert.notNull(fromNode, "The fromNode can not be null null");
        Assert.notNull(toNode, "The toNode can not be null null");
        Assert.notNull(requiredState, "The requireState can not be null null");
        Assert.isTrue(fromNode.getPossibleStates().contains(requiredState), "The transition's requiredState, must be one of the possible states of the fromNode");
 
        //Force all transitioning between groups to be forked
        if(!fromNode.getGroup().getId().equals(toNode.getGroup().getId())){
            return add(fromNodeName, requireStateName, toNodeName, FlowType.Forking);
        }
        
        return add(fromNodeName, requireStateName, toNodeName, fromNode.getFlowType());
    }
    
    @Transactional
    public NodeTransitionDto add(String fromNodeName, String requireStateName, String toNodeName, FlowType fork) {
        
        final Node fromNode = nodeRepository.findByName(fromNodeName);
        final State requiredState = stateRepository.getByName(requireStateName);
        final Node toNode = nodeRepository.findByName(toNodeName);
        
        Assert.notNull(fromNode, "The fromNode can not be null null");
        Assert.notNull(toNode, "The toNode can not be null null");
        Assert.notNull(requiredState, "The requireState can not be null null");
        Assert.isTrue(fromNode.getPossibleStates().contains(requiredState), "The transition's requiredState, must be one of the possible states of the fromNode");
 
        if(fork == FlowType.Forking){
            Assert.notNull(toNode.getGroup().getStartNode(),"The target node of a forking transition has to be the starting node of the target NodeGroup/Process");
            Assert.isTrue(toNode.getGroup().getStartNode().equals(toNode), "The target node of a forking transition has to be the starting node of the target NodeGroup/Process");
        }
        
        NodeTransition nodeTransition = new NodeTransition(fromNode, requiredState, toNode);
        nodeTransition.setFlowType(fork);
        fromNode.setFlowType(fork);
        nodeRepository.save(fromNode);
        return NodeTransitionDtoMapper.fromTransition(transitionRepository.save(nodeTransition));
    }

    @Transactional
    public void delete(String node, String state) {
        NodeTransition nt  = transitionRepository.getTransition(node, state);
        Assert.notNull(nt, String.format("node transition for node '%s' and state '%s' not found", node, state));
        transitionRepository.delete(nt);
    }

    public List<NodeTransitionDto> get(String node) {
        List<NodeTransition> nts = transitionRepository.findTransitionsByNode(node);
        return NodeTransitionDtoMapper.fromTransitionList(nts);
    }
    
    public List<NodeTransitionDto> findByNode(String node) {
        return NodeTransitionDtoMapper.fromTransitionList(transitionRepository.findTransitionsByNode(node));
    }
    
    public NodeTransitionDto getTransition(String node,String stateName) {
        return NodeTransitionDtoMapper.fromTransition(transitionRepository.getTransition(node,stateName));
    }
    
    public Long count() {
        return transitionRepository.count();
    }

}
