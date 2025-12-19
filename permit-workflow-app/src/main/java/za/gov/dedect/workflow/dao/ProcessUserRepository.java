package za.gov.dedect.workflow.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import za.gov.dedect.workflow.domain.ProcessUser;

public interface ProcessUserRepository extends JpaRepository<ProcessUser, Long> {

    @Query("select pu from ProcessUser pu where LOWER(pu.name) = LOWER(?1)")
    ProcessUser getByName(String name);
}
