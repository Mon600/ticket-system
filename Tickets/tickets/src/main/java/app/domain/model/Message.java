package app.domain.model;

import app.domain.model.base.BaseModel;
import lombok.Getter;
import lombok.Setter;
import lombok.SuperBuilder;

import java.util.UUID;

@Getter
@Setter
@SuperBuilder
public class Message extends BaseModel {
    private String text;
    private UUID userUuid;
    private String userRole;
    private UUID ticketUuid;
}