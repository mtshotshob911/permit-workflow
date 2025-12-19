package za.gov.dedect.workflow.dao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.transaction.annotation.Transactional;
import za.gov.dedect.workflow.domain.Node;
import za.gov.dedect.workflow.domain.enums.FlowType;

import java.util.List;

@Transactional
public interface NodeRepository extends PagingAndSortingRepository<Node, Long> {
   
    @Query("select n from Node n where n.name = ?1")
    Node findByName(String name);
    
    Node findByNameAndFlowType( String name, FlowType flowType);
    
    @Query("select n from Node n where n.group.name = ?1")
    List<Node> findByGroupName(String nodegroup,Pageable pageable);

    @Query("select n from Node n where n.group.name = ?1 and n.name = ?2")
    Node findByGroupAndNodeName(String nodegroup, String node);

    List<Node> findByRole_Name(String roleName);
}
