package app.application.cases;

import app.application.commands.MessageCreationCommand;
import app.application.commands.MessageEditCommand;
import app.application.commands.TicketCreationCommand;
import app.application.mapper.base.CommandMapper;
import app.domain.model.Message;
import app.domain.model.Ticket;
import app.domain.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageCases {
    private final MessageService messageService;
    private final CommandMapper<MessageCreationCommand, Message> messageCommandMapper;

    @Transactional(rollbackFor = Exception.class)
    public Message create(MessageCreationCommand command, UUID ticketUuid) {
        Message message = messageCommandMapper.toDomainFromCreation(command);
        message.setTicketUuid(ticketUuid);
        return messageService.create(message);
    }

    @Transactional(rollbackFor = Exception.class)
    public Message edit(MessageEditCommand command) {
        return messageService.edit(command.messageUuid(), command.text());
    }

    @Transactional(rollbackFor = Exception.class)
    public Message delete(UUID messageId) {
        return messageService.delete(messageId);
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public List<Message> getByTicketUuid(UUID ticketUuid) {
        return messageService.getByTicketUuid(ticketUuid);
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public List<Message> getByTicketUuidAndText(UUID ticketUuid, String text) {
        return messageService.getByTextAndTicketUuid(text, ticketUuid);
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public Message getById(UUID messageId) {
        return messageService.get(messageId);
    }
}