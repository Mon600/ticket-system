package app.api.web.controller;

import app.api.web.dto.UserData;
import app.api.web.dto.request.CreateMessageRequest;
import app.api.web.dto.request.EditMessageRequest;
import app.api.web.dto.response.MessageResponse;
import app.api.web.mapper.MessageWebMapper;
import app.application.cases.MessageCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageController {
    private final MessageCases messageCases;
    private final MessageWebMapper mapper;

    @GetMapping("/get/ticket/{uuid}")
    public List<MessageResponse> getByTicketUuid(
            @PathVariable("uuid")
            UUID ticketUuid) {
        return messageCases.getByTicketUuid(ticketUuid).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping("/create")
    public MessageResponse send(
            @RequestBody
            @Valid
            CreateMessageRequest request) {
        UserData userData = new UserData(UUID.randomUUID(), "CLIENT");
        return mapper.toResponse(
                messageCases.create(
                        mapper.toCreationCommand(
                                request.message().text(),
                                userData
                        ),
                        request.ticketUuid()
                )
        );
    }

    @PatchMapping("/edit/{uuid}")
    public MessageResponse edit(
            @PathVariable("uuid")
            UUID messageUuid,

            @RequestBody
            @Valid
            EditMessageRequest request) {
        return mapper.toResponse(
                messageCases.edit(
                        mapper.toEditCommand(request, messageUuid)
                )
        );
    }

    @DeleteMapping("/delete/{uuid}")
    public MessageResponse deleteByUuid(@PathVariable("uuid") UUID messageUuid) {
        return mapper.toResponse(
                messageCases.delete(messageUuid)
        );
    }
}