package app.domain.model;

import app.domain.model.base.BaseModel;
import app.domain.model.enums.Cause;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.SuperBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@SuperBuilder
public class Ticket extends BaseModel {
    private String title;
    private UUID clientUuid;
    private UUID employeeUuid;
    private Cause cause;
    private Boolean isClosed;
    @Builder.Default
    private List<UUID> messages = new ArrayList<>();

    public void addMessage(UUID uuid) {
        messages.add(uuid);
    }
}