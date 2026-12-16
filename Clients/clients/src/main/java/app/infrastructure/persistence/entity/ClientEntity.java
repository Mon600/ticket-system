package app.infrastructure.persistence.entity;

import app.infrastructure.persistence.entity.base.BaseUserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "client")
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClientEntity  extends BaseUserEntity {
    @Column(name = "last_consult")
    private Instant lastConsult;

}