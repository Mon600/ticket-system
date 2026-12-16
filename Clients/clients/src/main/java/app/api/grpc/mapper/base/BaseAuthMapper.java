package app.api.grpc.mapper.base;

import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.auth.commands.ChangePasswordCommand;
import app.application.cases.auth.commands.LoginCommand;
import app.application.cases.auth.commands.ResetPasswordCommand;
import app.application.cases.auth.commands.ResetTokenCommand;
import app.application.cases.token.results.TokenPair;
import app.generated.*;
import org.mapstruct.Mapper;

@Mapper(config = GrpcMapperConfig.class)
public interface BaseAuthMapper {
    LoginCommand fromLoginDto(LoginRequest requestDto);
    ChangePasswordCommand fromChangePasswordDto(ChangePasswordRequest requestDto);
    ResetPasswordCommand fromResetPasswordDto(ResetPasswordRequest requestDto);
    ResetTokenCommand fromResetTokenDto(ResetTokenRequest requestDto);
    TokenPairResponse fromTokenDto(TokenPair dto);
}