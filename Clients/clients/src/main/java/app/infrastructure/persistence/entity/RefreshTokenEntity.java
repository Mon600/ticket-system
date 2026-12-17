package app.infrastructure.persistence.entity;

import app.domain.model.Role;
import app.infrastructure.persistence.entity.base.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@SuperBuilder
@Table(name = "refresh_token", indexes = {
        @Index(name = "idx_user_id", columnList = "user_uuid"),
        @Index(name = "idx_hash_and_revoked", columnList = "token_hash, revoked")
})
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshTokenEntity extends BaseAuditableEntity {
    @Id
    private UUID id;

    @Column(name = "token_hash", nullable = false, updatable = false, unique = true, length = 64)
    private String hashedToken;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @Column(name =  "user_uuid", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "user_role", nullable = false, updatable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private Role userRole;

    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private Boolean revoked = false;

}