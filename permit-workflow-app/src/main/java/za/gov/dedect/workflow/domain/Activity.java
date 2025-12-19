package za.gov.dedect.workflow.domain;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@Table(name = "pe_activity")
@Inheritance(strategy = InheritanceType.JOINED)
public class Activity extends AbstractAuditableEntity {

    @NotNull
    @ManyToOne
    @JoinColumn(name = "pe_process_instance_id", nullable = false)
    private ProcessInstance processInstance;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pe_start_node_id")
    private Node startNode;

    @ManyToOne
    @JoinColumn(name = "pe_state_id")
    private State state;

    @ManyToOne
    @JoinColumn(name = "pe_target_node_id")
    private Node targetNode;

    public Activity() {
    }

    public Activity(ProcessInstance processInstance, Node startNode, Node endNode,State state) {
        super();
        this.processInstance = processInstance;
        this.startNode = startNode;
        this.targetNode = endNode;
        this.state = state;
    }

    public ProcessInstance getProcessInstance() {
        return processInstance;
    }

    public void setProcessInstance(ProcessInstance processInstance) {
        this.processInstance = processInstance;
    }

    public Node getStartNode() {
        return startNode;
    }

    public void setStartNode(Node startNode) {
        this.startNode = startNode;
    }

    public Node getTargetNode() {
        return targetNode;
    }

    public void setTargetNode(Node targetNode) {
        this.targetNode = targetNode;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 97 * hash + Objects.hashCode(this.processInstance);
        hash = 97 * hash + Objects.hashCode(this.startNode);
        hash = 97 * hash + Objects.hashCode(this.state);
        hash = 97 * hash + Objects.hashCode(this.targetNode);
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
        final Activity other = (Activity) obj;
        if (!Objects.equals(this.processInstance, other.processInstance)) {
            return false;
        }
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
