package app.infrastructure.config;

import app.domain.port.repository.base.BaseRepository;
import app.domain.service.MessageService;
import app.domain.service.TicketService;
import app.infrastructure.adapter.repository.MessageRepositoryAdapter;
import app.infrastructure.adapter.repository.TicketRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

    @Bean
    public TicketService ticketService(TicketRepositoryAdapter repository) {
        return new TicketService(repository);
    }

    @Bean
    public MessageService messageService(MessageRepositoryAdapter repository) {
        return new MessageService(repository);
    }
}