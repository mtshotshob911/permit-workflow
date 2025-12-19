package za.gov.dedect.workflow.domain;

import za.gov.dedect.workflow.domain.enums.FlowType;
import java.util.Objects;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Set;
import java.util.TreeSet;

@Entity
@Table(name = "pe_node")
@Inheritance(strategy = InheritanceType.JOINED)
public class Node extends AbstractAuditableEntity implements Comparable<Node> {

    @NotNull
    @ManyToOne
    @JoinColumn(name = "pe_node_group_id", nullable = false)
    private NodeGroup group;

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "flow_type", nullable = false)
    private FlowType flowType = FlowType.Normal; 

    @NotNull
    @Column(name = "description", nullable = false)
    private String description;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "pe_role_id", nullable = false)
    private ProcessRole role;
    
    
    @ManyToOne
    @JoinColumn(name = "pe_receive_role_id", nullable = true)
    private ProcessRole receiveRole; //Only uses for nodes of flowtype:ReceiveMessage

    @OneToMany(mappedBy = "node",fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<State> possibleStates = new TreeSet<>();


    public Node() {
        super();
    }

    public Node(String name, String description) {
        super();
        this.name = name;
        this.description = description;
    }

    public Node(String name, String description, ProcessRole role) {
        this.name = name;
        this.description = description;
        this.role = role;
    }
    

    public NodeGroup getGroup() {
        return group;
    }

    public void setGroup(NodeGroup group) {
        this.group = group;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String descripition) {
        this.description = descripition;
    }

    public ProcessRole getRole() {
        return role;
    }

    public void setRole(ProcessRole role) {
        this.role = role;
    }

    public ProcessRole getReceiveRole() {
        return receiveRole;
    }

    public void setReceiveRole(ProcessRole receiveRole) {
        this.receiveRole = receiveRole;
    }

    public Set<State> getPossibleStates() {
        return possibleStates;
    }

    public void addPossibleState(State possibleState) {
        possibleState.setNode(this);
        this.possibleStates.add(possibleState);
    }

    public void removePossibleState(State possibleState) {
        this.possibleStates.remove(possibleState);
    }

    public FlowType getFlowType() {
        return flowType;
    }

    public void setFlowType(FlowType flowType) {
        this.flowType = flowType;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 29 * hash + Objects.hashCode(this.name);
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
        final Node other = (Node) obj;
        if (!Objects.equals(this.name, other.name)) {
            return false;
        }
        return true;
    }

    @Override
    public int compareTo(Node node) {
        return node.getName().compareTo(getName());
    }

}
