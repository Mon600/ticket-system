package app.web.controller;

import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ticket")
public class TicketController {

    @GetMapping("get/{uuid}")
    public void getByUuid(@Param("uuid")UUID uuid) {
        return; //TODO: Сделать вызов логики получения тикета
    }

    @PostMapping("/create")
    public void create() { //TODO: Добавить DTO тикета с валидацией
        return; //TODO: Сделать вызов логики создания тикета
    }

    @PatchMapping("/close")
    public void close() {
        return; //TODO: сделать логику закрытия тикета
    }
}