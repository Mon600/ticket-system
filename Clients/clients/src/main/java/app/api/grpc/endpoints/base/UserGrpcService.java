package app.api.grpc.endpoints.base;

import app.api.grpc.mapper.base.BaseUserGrpcMapper;
import app.api.grpc.support.ContextHelper;
import app.application.cases.user.base.UserCases;
import app.domain.model.base.BaseUserModel;
import app.generated.DataRequest;
import app.generated.EmailRequest;
import app.generated.IdRequest;
import com.google.protobuf.Empty;
import com.google.protobuf.GeneratedMessage;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

/**
 * Comman logic for users CRUD Grpc services
 * @param <D> - Domain model type
 * @param <A> - Application model type
 */

@RequiredArgsConstructor
public class UserGrpcService<D extends BaseUserModel, A extends Record, R extends GeneratedMessage> {
    private final UserCases<D, A> userCases;
    private final BaseUserGrpcMapper<A, R> mapper;

    public void getMe(Empty request, StreamObserver<R> responseObserver) {
        UUID uuid = ContextHelper.getUserIdFromContext();
        responseObserver.onNext(mapper.toProto(userCases.getUserByID(uuid)));
        responseObserver.onCompleted();
    }

    public void getById(IdRequest request, StreamObserver<R> responseObserver) {
        responseObserver.onNext(mapper.toProto(userCases.getUserByID(UUID.fromString(request.getUuid()))));
        responseObserver.onCompleted();
    }

    public void getByEmail(EmailRequest request, StreamObserver<R> responseObserver) {
        responseObserver.onNext(mapper.toProto(userCases.getUserByEmail(request.getEmail())));
        responseObserver.onCompleted();
    }

    public void edit(DataRequest request, StreamObserver<R> responseObserver) {
        UUID uuid = ContextHelper.getUserIdFromContext();
        responseObserver.onNext(
                mapper.toProto(
                        userCases.editUser(
                                mapper.toEditCommand(uuid,request)
                        )
                )
        );
        responseObserver.onCompleted();
    }

    public void delete(Empty request, StreamObserver<R> responseObserver) {
        UUID uuid = ContextHelper.getUserIdFromContext();
        responseObserver.onNext(mapper.toProto(userCases.deleteUser(uuid)));
        responseObserver.onCompleted();
    }
}