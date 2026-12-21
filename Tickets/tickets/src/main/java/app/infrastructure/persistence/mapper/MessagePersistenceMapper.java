package app.infrastructure.persistence.mapper;

import app.domain.model.Message;
import app.infrastructure.persistence.entity.MessageEntity;
import app.infrastructure.persistence.mapper.base.BasePersistenceMapper;
import app.infrastructure.persistence.mapper.config.PersistenceMapperConfig;
import org.mapstruct.Mapper;


@Mapper(config = PersistenceMapperConfig.class)
public interface MessagePersistenceMapper extends BasePersistenceMapper<Message, MessageEntity> {
    @Override
    Message toDomain(MessageEntity entity);

    @Override
    MessageEntity toEntity(Message domain);
}