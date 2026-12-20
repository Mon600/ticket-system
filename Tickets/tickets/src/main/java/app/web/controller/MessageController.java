package app.web.controller;

import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/message")
public class MessageController {
    @GetMapping("/get/ticket/{uuid}")
    public void getByTicketUuid(@Param("uuid")UUID ticketUuid) {
        return; // TODO: сделать вызов логики получения всех сообщений в тикете
    }

    @PostMapping("/create")
    public void send() {
        return; // TODO: вызов логики создания/отправки сообщения в тикет
    }

    @PatchMapping("/edit")
    public void edit() {
        return; // TODO: вызов логики изменения сообщений
    }

    @DeleteMapping("/delete/{uuid}")
    public void deleteByUuid(@Param("uuid") UUID messageUuid) {
        return; // TODO: вызов логики удаления сообщения по uuid
    }
}