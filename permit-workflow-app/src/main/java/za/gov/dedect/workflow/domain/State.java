package za.gov.dedect.workflow.domain;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@Table(name = "pe_state")
@Inheritance(strategy = InheritanceType.JOINED)
public class State extends AbstractAuditableEntity implements Comparable<State> {

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @NotNull
    @Column(name = "description", nullable = false)
    private String description;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "pe_node_id", nullable = false)
    private Node node;

    State() {
        super();
    }

    public State(String name, String description) {
        super();
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Node getNode() {
        return node;
    }

    public void setNode(Node node) {
        this.node = node;
    }

    @Override
    public int compareTo(State other) {
        if (other.getName() == null) {
            return -1;
        }
        return other.getName().compareTo(this.getName());
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 89 * hash + Objects.hashCode(this.name);
        return hash;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        
        State object = (State) o;

        if (!name.equals(object.name)) {
            return false;
        }

        return true;
    }

}
