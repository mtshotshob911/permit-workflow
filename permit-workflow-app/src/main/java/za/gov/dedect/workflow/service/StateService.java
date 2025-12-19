package za.gov.dedect.workflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.gov.dedect.workflow.dao.NodeRepository;
import za.gov.dedect.workflow.dao.StateRepository;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.State;
import za.gov.dedect.workflow.dto.StateDto;
import za.gov.dedect.workflow.dto.map.StateDtoMapper;

@Service
public class StateService {

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private StateRepository stateRepository;

    @Transactional
    public StateDto addNodePossibleState(StateDto dto) {
        State state = new State(dto.getName(), dto.getDescription());
        Node node = nodeRepository.findByName(dto.getNode());
        node.addPossibleState(state);
        node= nodeRepository.save(node);
        return StateDtoMapper.fromState(state);
    }

    @Transactional
    public StateDto updateNodePossibleState(String stateName, String description) {
        State state = stateRepository.getByName(stateName);
        state.setDescription(description);
        state = stateRepository.save(state);
        return StateDtoMapper.fromState(state);
    }

    @Transactional
    public void removeNodePossibleState(String stateName) {
        State state = stateRepository.getByName(stateName);
        state.getNode().removePossibleState(state);
        nodeRepository.save(state.getNode());
        stateRepository.delete(state);
    }

    public StateDto getState(String state) {
        State s = stateRepository.getByName(state);
        if(s == null) {return null;}
        return StateDtoMapper.fromState(s);
    }
    
}
