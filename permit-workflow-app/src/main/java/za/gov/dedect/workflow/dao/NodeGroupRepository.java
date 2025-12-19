package za.gov.dedect.workflow.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.transaction.annotation.Transactional;
import za.gov.dedect.workflow.domain.NodeGroup;

@Transactional
public interface NodeGroupRepository extends PagingAndSortingRepository<NodeGroup, Long> {

    @Query("select ng from NodeGroup ng where ng.name = ?1")
    NodeGroup getByName(String name);

}
