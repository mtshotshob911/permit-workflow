package za.gov.dedect.workflow.domain;

import java.util.Objects;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "pe_role")
@Inheritance(strategy = InheritanceType.JOINED)
public class ProcessRole extends AbstractAuditableEntity {

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description")
    private String description;

    ProcessRole() {
        super();
    }

    public ProcessRole(String name) {
        super();
        this.name = name;
    }

    public ProcessRole(String name, String description) {
        super();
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
        
        ProcessRole object = (ProcessRole) o;

        if (!name.equals(object.name)) {
            return false;
        }

        return true;
    }

}
