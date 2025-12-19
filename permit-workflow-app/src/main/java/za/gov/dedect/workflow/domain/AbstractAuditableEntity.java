package za.gov.dedect.workflow.domain;

import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Auditable;
import org.springframework.data.jpa.domain.AbstractPersistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.AttributeOverride;
import javax.persistence.Column;
import javax.persistence.EntityListeners;
import javax.persistence.MappedSuperclass;
import javax.validation.constraints.NotNull;
import java.util.Comparator;
import java.util.Optional;

@MappedSuperclass
@AttributeOverride(name = "id", column = @Column(name = "id"))
@EntityListeners(AuditingEntityListener.class)
public class AbstractAuditableEntity extends AbstractPersistable<Long> implements Auditable<String, Long, LocalDateTime> {


    @NotNull
    @CreatedBy
    @Column(name="created_by")
    private String createdBy;

    @NotNull
    @CreatedDate
    @UpdateTimestamp
    @Type(type = "java.time.LocalDateTime")
    @Column(name="created_date")
    private LocalDateTime createdDate = LocalDateTime.now();

    @NotNull
    @LastModifiedBy
    @Column(name="modified_by")
    private String lastModifiedBy;

    @NotNull
    @LastModifiedDate

    @Type(type = "java.time.LocalDateTime")
    @Column(name="modified_date")
    private LocalDateTime lastModifiedDate = LocalDateTime.now();

    public static Comparator<AbstractAuditableEntity> modifiedDateComparator = new Comparator<AbstractAuditableEntity>() {
        @Override
        public int compare(AbstractAuditableEntity a1, AbstractAuditableEntity a2) {
            LocalDateTime d1 = a1.getLastModifiedDate().get();
            LocalDateTime d2 = a2.getLastModifiedDate().get();

            //DESC order
            return d2.compareTo(d1);
        }
    };

    @Override
    public Optional<String> getCreatedBy() {
        return Optional.of(createdBy);
    }


    @Override
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public Optional<LocalDateTime> getCreatedDate() {
        return Optional.of(createdDate);
    }


    @Override
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public Optional<String> getLastModifiedBy() {
        return Optional.of(lastModifiedBy);
    }

    @Override
    public void setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    @Override
    public Optional<LocalDateTime> getLastModifiedDate() {
        return Optional.of(lastModifiedDate);
    }

    @Override
    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }
}
