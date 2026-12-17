package app.api.grpc.mapper;


import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.token.results.TokenPair;
import app.generated.IsValidTokenResponse;
import app.generated.LogoutResponse;
import app.generated.TokenPairResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(config = GrpcMapperConfig.class)
public interface TokenGrpcMapper {

    TokenPairResponse toProto(TokenPair application);

    @Mapping(target = "accessToken", source = "access")
    @Mapping(target = "refreshToken", source = "refresh")
    TokenPair toApplication(String access, String refresh);

    default IsValidTokenResponse toValidTokenResponse(boolean isValid) {
        return IsValidTokenResponse.newBuilder()
                .setIsValid(isValid)
                .build();
    }

    default LogoutResponse toLogoutResponse(boolean logoutStatus) {
        return LogoutResponse.newBuilder()
                .setLogoutStatus(logoutStatus)
                .build();
    }
}