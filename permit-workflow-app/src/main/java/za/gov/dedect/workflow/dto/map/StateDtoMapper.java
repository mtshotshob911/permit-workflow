package za.gov.dedect.workflow.dto.map;

import za.gov.dedect.workflow.domain.State;
import za.gov.dedect.workflow.dto.StateDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class StateDtoMapper {

    public static State fromStateDto(StateDto dto) {
        return new State(dto.getName(), dto.getDescription());
    }

    public static List<StateDto> fromStateList(Set<State> states) {
        List<StateDto> dtos = new ArrayList<>(states.size());
        for (State state : states) {
            dtos.add(fromState(state));
        }
        return dtos;
    }

    public static StateDto fromState(State state) {
        StateDto dto = new StateDto(state.getNode().getName(), state.getName(), state.getDescription());
        dto.setId(state.getId());
        return dto;
    }

}
