package app.infrastructure.persistence.mapper;

import app.domain.model.Message;
import app.domain.model.Ticket;
import app.infrastructure.persistence.entity.MessageEntity;
import app.infrastructure.persistence.mapper.config.PersistenceMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(config = PersistenceMapperConfig.class, uses= TicketPersistenceMapper.class)
public interface MessagePersistenceMapper {
    @Mapping(target = "ticketUuid", source = "entity.ticket.id")
    Message toDomain(MessageEntity entity);

    @Mapping(target = "id", source = "domain.id")
    @Mapping(target = "createdAt", source = "domain.createdAt")
    @Mapping(target = "updatedAt", source = "domain.updatedAt")
    @Mapping(target = "version", source = "domain.version")
    @Mapping(target = "ticket", source = "ticket")
    MessageEntity toEntity(Message domain, Ticket ticket);
}