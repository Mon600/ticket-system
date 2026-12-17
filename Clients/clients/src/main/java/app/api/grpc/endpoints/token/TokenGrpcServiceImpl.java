package app.api.grpc.endpoints.token;

import app.api.grpc.mapper.TokenGrpcMapper;
import app.api.grpc.support.ContextHelper;
import app.application.cases.token.TokenCases;
import app.generated.*;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
@AllArgsConstructor
public class TokenGrpcServiceImpl extends TokenServiceGrpc.TokenServiceImplBase {
    private final TokenCases tokenCases;
    private final TokenGrpcMapper mapper;

    @Override
    public void validateToken(TokenRequest message, StreamObserver<IsValidTokenResponse> responseObserver) {
        String accessToken = ContextHelper.getAccessTokenFromContext();
        responseObserver.onNext(
                mapper.toValidTokenResponse(
                        tokenCases.validateTokens(
                                mapper.toApplication(accessToken, message.getToken()
                                )
                        )
                )
        );
        responseObserver.onCompleted();
    }

    @Override
    public void refreshToken(TokenRequest message, StreamObserver<TokenPairResponse> responseObserver) {
        responseObserver.onNext(
                mapper.toProto(
                        tokenCases.refreshTokens(message.getToken()
                        )
                )
        );
        responseObserver.onCompleted();
    }

    @Override
    public void logout(TokenRequest message, StreamObserver<LogoutResponse> responseObserver) {
        String accessToken = ContextHelper.getAccessTokenFromContext();
        tokenCases.logout(mapper.toApplication(accessToken, message.getToken()));
        responseObserver.onNext(mapper.toLogoutResponse(true));
        responseObserver.onCompleted();
    }
}