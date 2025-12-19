package za.gov.dedect.workflow.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import za.gov.dedect.workflow.domain.ProcessRole;

public interface ProcessRoleRepository extends PagingAndSortingRepository<ProcessRole, Long> {
    @Query("select pr from ProcessRole pr where pr.name = ?1")
    ProcessRole getByName(String name);
}
