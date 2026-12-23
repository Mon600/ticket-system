package app.api.web.controller;

import app.api.web.dto.UserData;
import app.api.web.dto.request.CreateTicketRequest;
import app.api.web.dto.request.EditTicketRequest;
import app.api.web.dto.response.TicketResponse;
import app.api.web.mapper.TicketWebMapper;
import app.application.cases.TicketCases;
import app.domain.model.Ticket;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketCases ticketCases;
    private final TicketWebMapper ticketWebMapper;

    @PostMapping("/create")
    public TicketResponse create(
            @Valid
            @RequestBody
            CreateTicketRequest request) {
        UserData data = new UserData(UUID.randomUUID(), "CLIENT");
        return ticketWebMapper.toResponse(
                ticketCases.create(
                        ticketWebMapper.toCreationCommand(request, data)
                )
        );
    }

    @GetMapping("/get/{uuid}")
    public TicketResponse getByUuid(@PathVariable("uuid")UUID uuid) {
        return ticketWebMapper.toResponse(
                ticketCases.get(uuid)
        );
    }

    @GetMapping("/get/filtered")
    public List<TicketResponse> getFilteredByStatus(@RequestParam Boolean isClosed) {
        return ticketCases.getAllByStatus(isClosed).stream()
                .map(ticketWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/get/filtered/last")
    public TicketResponse getLastFilteredByStatus(@RequestParam Boolean isClosed) {
        return ticketWebMapper.toResponse(ticketCases.getOneByStatus(isClosed));
    }

    @PatchMapping("/edit/{uuid}")
    public TicketResponse edit(@PathVariable("uuid")UUID uuid, @Valid @RequestBody EditTicketRequest request) {
        return ticketWebMapper.toResponse(
                ticketCases.edit(
                        ticketWebMapper.toEditCommand(request, uuid)
                )
        );
    }

    @DeleteMapping("/delete/{uuid}")
    public TicketResponse delete(@PathVariable("uuid")UUID uuid) {
        return ticketWebMapper.toResponse(
                ticketCases.delete(uuid)
        );
    }
}