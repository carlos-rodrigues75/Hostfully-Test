package com.carloscosta.hostfullytest;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Base entity to be extended by all JPA entities.
 * <p></p>
 * This class include common fields used by entities,
 * like id, createdAt, updatedAt, deletedAt, etc.
 *
 */
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Getter
    @Setter // setter visible for testing
    private UUID id;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    protected Instant createdAt;

    @LastModifiedDate
    @Column(name = "last_modified_at")
    protected Instant lastModifiedAt;

    @Column(name = "deleted_at")
    protected Instant deletedAt;

    @Version
    protected int version;
}
