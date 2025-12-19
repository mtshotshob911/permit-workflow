package za.gov.dedect.workflow.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import za.gov.dedect.workflow.domain.NodeTransition;
import za.gov.dedect.workflow.domain.State;

import java.util.List;

public interface NodeTransitionRepository extends JpaRepository<NodeTransition, Long> {

    @Query("select nt from NodeTransition nt where nt.startNode.id = ?1 and nt.state = ?2")
    NodeTransition getNextTransition(Long currentNodeId, State currentState);

    @Query("select nt from NodeTransition nt where nt.startNode.name = ?1 and nt.state = ?2")
    NodeTransition getNextTransition(String nodeName, State currentState);

    @Query("select nt from NodeTransition nt where nt.startNode.name = ?1 and nt.state.name = ?2")
    NodeTransition getTransition(String currentNode, String currentState);

    @Query("select nt from NodeTransition nt where nt.startNode.name = ?1")
    List<NodeTransition> findTransitionsByNode(String nodeName);
    
    @Query("select nt from NodeTransition nt where nt.startNode.id = ?1 OR nt.targetNode.id = ?1")
    List<NodeTransition> findTransitionsByNode(Long id);
    
    @Query("select nt from NodeTransition nt where nt.targetNode.name = ?1")
    List<NodeTransition> findNodeTransitionsByTargetNode(String targetNodeName);
}
