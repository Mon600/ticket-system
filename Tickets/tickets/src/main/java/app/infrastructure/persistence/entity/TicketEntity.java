package app.infrastructure.persistence.entity;

import app.domain.model.enums.Cause;
import app.infrastructure.persistence.entity.base.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@Table(name = "tickets",
        indexes = {
        @Index(name = "idx_client_uuid", columnList = "client_uuid"),
        @Index(name = "idx_emloyee_uuid", columnList = "employee_uuid"),
        @Index(name = "idx_cause", columnList = "cause")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketEntity extends BaseAuditableEntity {
    @Column(name = "title", length = 128, nullable = false)
    private String title;

    @Column(name = "client_uuid", nullable = false, updatable = false)
    private UUID clientUuid;

    @Column(name = "employee_uuid")
    @Builder.Default
    private UUID employeeUuid = null;

    @Column(name = "cause", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Cause cause = Cause.ACCOUNT;

    @Column(name = "is_closed", nullable = false)
    @Builder.Default
    private Boolean isClosed = false;

    @Builder.Default
    @OneToMany(
            mappedBy = "ticket",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MessageEntity> messages = new ArrayList<>();
}