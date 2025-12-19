package za.gov.dedect.workflow.domain;

import java.util.Objects;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "pe_user")
@Inheritance(strategy = InheritanceType.JOINED)
public class ProcessUser extends AbstractAuditableEntity {

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @NotNull
    @Column(name = "internal_user", nullable = false)
    private Boolean internalUser = Boolean.FALSE;

    @NotNull
    @Column(name = "employer", nullable = false)
    private String employer;

    public ProcessUser() {
    }

    public ProcessUser(String employer, String name, Boolean internalUser) {
        this.employer = employer;
        this.name = name;
        this.internalUser = internalUser;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getInternalUser() {
        return internalUser;
    }

    public void setInternalUser(Boolean internalUser) {
        this.internalUser = internalUser;
    }

    public String getEmployer() {
        return employer;
    }

    public void setEmployer(String employer) {
        this.employer = employer;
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
        
        ProcessUser object = (ProcessUser) o;

        if (!name.equals(object.name)) {
            return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return "ProcessUser{" +
                "name='" + name + '\'' +
                ", internalUser=" + internalUser +
                ", employer='" + employer + '\'' +
                '}';
    }

}
