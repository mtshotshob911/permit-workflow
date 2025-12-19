package za.gov.dedect.workflow.domain;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "pe_node_group")
@Inheritance(strategy = InheritanceType.JOINED)
@NamedQueries(
        @NamedQuery(name = "NodeGroup_findByName", query = "select o from NodeGroup o where o.name = :name"))
public class NodeGroup extends AbstractAuditableEntity implements Comparable<NodeGroup> {

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @NotNull
    @Column(name = "description", nullable = false)
    private String description;

    @OneToOne
    @JoinColumn(name = "pe_start_node_id", nullable = true)
    private Node startNode;

    @OneToMany(mappedBy = "group", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<Node> nodes = new HashSet<Node>();

    NodeGroup() {
        super();
    }

    public NodeGroup(String name, String description) {
        super();
        this.name = name;
        this.description = description;
    }
    
    
    public NodeGroup(Long id, String name, String description) {
        super();
        this.setId(id);
        this.name = name;
        this.description = description;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Node getStartNode() {
        return startNode;
    }

    public void setStartNode(Node node) {
        for(Node other: this.getNodes()){
            if(other.equals(node)){
                this.startNode = node;
                return;
            }
        }
        throw new IllegalArgumentException(String.format("The node [%s] must be part of the groups nodes before it can be used", node.getName()));
    }

    public Set<Node> getNodes() {
        return nodes;
    }

    public void addNode(Node node) {
        nodes.add(node);
    }

    public void removeNode(Node node) {
        nodes.remove(node);
    }

    @Override
    public int compareTo(NodeGroup nodeGroup) {
        return nodeGroup.getName().compareTo(getName());
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        
        NodeGroup object = (NodeGroup) o;

        if (!name.equals(object.name)) {
            return false;
        }

        return true;
    }

}
