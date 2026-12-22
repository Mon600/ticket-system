package app.infrastructure.persistence.entity;

import app.infrastructure.persistence.entity.base.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Entity
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@Table(name = "messages", indexes = {
        @Index(name = "idx_ticket_uuid", columnList = "ticket_id")
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MessageEntity extends BaseAuditableEntity {
    @Column(name = "text", length = 1024, nullable = false)
    private String text;

    @Column(name = "user_uuid", nullable = false)
    private UUID userUuid;

    @Column(name = "user_role", nullable = false)
    private String userRole;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TicketEntity ticket;
}