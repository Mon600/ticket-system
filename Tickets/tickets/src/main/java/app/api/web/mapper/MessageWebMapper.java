package app.api.web.mapper;

import app.api.web.dto.UserData;
import app.api.web.dto.request.EditMessageRequest;
import app.api.web.dto.response.MessageResponse;
import app.api.web.mapper.base.BaseWebMapper;
import app.api.web.mapper.config.WebMapperConfig;
import app.application.commands.MessageCreationCommand;
import app.application.commands.MessageEditCommand;
import app.domain.model.Message;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(config = WebMapperConfig.class)
public interface MessageWebMapper extends BaseWebMapper<MessageResponse, Message> {
    @Override
    MessageResponse toResponse(Message domain);

    @Mapping(target = "userUuid", source = "userData.userId")
    @Mapping(target = "userRole", source = "userData.userRole")
    @Mapping(target = "text", source = "text")
    MessageCreationCommand toCreationCommand(String text, UserData userData);

    @Mapping(target = "messageUuid", source = "messageUuid")
    MessageEditCommand toEditCommand(EditMessageRequest request, UUID messageUuid);
}