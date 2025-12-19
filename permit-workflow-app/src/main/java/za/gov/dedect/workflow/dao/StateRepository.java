package za.gov.dedect.workflow.dao;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import za.gov.dedect.workflow.domain.State;

public interface StateRepository extends PagingAndSortingRepository<State, Long> {

    @Query("select s from State s where s.name = ?1")
    State getByName(String name);

    @Modifying
    @Query("delete from State s where s.name = ?1")
    int deleteState(String name);

}
