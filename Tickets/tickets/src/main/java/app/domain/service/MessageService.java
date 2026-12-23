package app.domain.service;

import app.domain.model.Message;
import app.domain.port.repository.MessageRepository;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;

    public Message get(UUID uuid) {
        return messageRepository.findById(uuid);
    }

    public List<Message> getByTicketUuid(UUID ticketUuid) {
        return messageRepository.findByTicketUuid(ticketUuid);
    }

    public List<Message> getByTextAndTicketUuid(String text, UUID ticketUuid) {
        return messageRepository.findByTextAndTicketUuid(ticketUuid, text);
    }

    public Message create(Message message)
    {
        return messageRepository.saveAndFlush(message);
    }

    public Message edit(UUID uuid, String text) {
        Message existsMessage = messageRepository.findById(uuid);
        existsMessage.setText(text);
        return messageRepository.save(existsMessage);
    }

    public Message delete(UUID uuid) {
        return messageRepository.delete(uuid);
    }
}