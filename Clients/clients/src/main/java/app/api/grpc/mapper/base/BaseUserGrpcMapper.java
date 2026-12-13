package app.api.grpc.mapper.base;

import app.application.cases.user.commands.EditCommand;
import app.generated.DataRequest;
import com.google.protobuf.GeneratedMessage;

import java.util.UUID;

/**
 * @param <A> - Application model type
 * @param <R> - Response model type
 */
public interface BaseUserGrpcMapper <A extends Record, R extends GeneratedMessage> {
    R toProto(A result);

    EditCommand toEditCommand(UUID uuid, DataRequest dataRequest);

}