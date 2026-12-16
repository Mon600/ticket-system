package app.infrastructure.persistence.entity;

import app.infrastructure.persistence.entity.base.BaseUserEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "employee")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmployeeEntity extends BaseUserEntity {
}