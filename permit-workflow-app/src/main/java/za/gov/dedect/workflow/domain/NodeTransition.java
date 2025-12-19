package za.gov.dedect.workflow.domain;

import za.gov.dedect.workflow.domain.enums.FlowType;
import java.util.Objects;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Table(
        name = "pe_node_transition",
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"start_queue_id", "current_state_id"})}
)
@Inheritance(strategy = InheritanceType.JOINED)
public class NodeTransition extends AbstractAuditableEntity {

    @NotNull
    @ManyToOne
    @JoinColumn(name = "start_queue_id", nullable = false)
    private Node startNode;

    @NotNull
    @OneToOne
    @JoinColumn(name = "current_state_id", nullable = false)
    private State state;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "target_queue_id", nullable = false)
    private Node targetNode;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "flow_type", nullable = false)
    private FlowType flowType = FlowType.Normal; 

    NodeTransition() {
        super();
    }

    public NodeTransition(Node node, State state, Node targetNode) {
        super();
        this.startNode = node;
        this.state = state;
        this.targetNode = targetNode;
    }

    public Node getStartNode() {
        return startNode;
    }

    public State getState() {
        return state;
    }

    public Node getTargetNode() {
        return targetNode;
    }

    public void setTargetNode(Node targetNode) {
        this.targetNode = targetNode;
    }

    public FlowType getFlowType() {
        return flowType;
    }

    public void setFlowType(FlowType flowType) {
        this.flowType = flowType;
    }
    
    @Override
    public String toString() {
        return "NodeTransition{"
                + "node=" + startNode
                + ", state=" + state
                + ", targetNode=" + targetNode
                + '}';
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 41 * hash + Objects.hashCode(this.startNode);
        hash = 41 * hash + Objects.hashCode(this.state);
        hash = 41 * hash + Objects.hashCode(this.targetNode);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final NodeTransition other = (NodeTransition) obj;
        if (!Objects.equals(this.startNode, other.startNode)) {
            return false;
        }
        if (!Objects.equals(this.state, other.state)) {
            return false;
        }
        if (!Objects.equals(this.targetNode, other.targetNode)) {
            return false;
        }
        return true;
    }

}
