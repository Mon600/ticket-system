package app.infrastructure.persistence.mapper;

import app.domain.model.Ticket;
import app.infrastructure.persistence.entity.MessageEntity;
import app.infrastructure.persistence.entity.TicketEntity;
import app.infrastructure.persistence.mapper.base.BasePersistenceMapper;
import app.infrastructure.persistence.mapper.config.PersistenceMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(config = PersistenceMapperConfig.class)
public interface TicketPersistenceMapper extends BasePersistenceMapper<Ticket, TicketEntity> {
    @Override

    Ticket toDomain(TicketEntity entity);

    @Override
    @Mapping(target = "messages", ignore = true)
    TicketEntity toEntity(Ticket domain);

    default UUID map(MessageEntity messageEntity) {
        return messageEntity != null ? messageEntity.getId() : null;
    }
}