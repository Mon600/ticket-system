package app.domain.model.base;

import lombok.Getter;
import lombok.Setter;
import lombok.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
public class BaseModel {
    protected UUID id;
    protected Instant createdAt;
    protected Instant updatedAt;
    protected Long version;
}