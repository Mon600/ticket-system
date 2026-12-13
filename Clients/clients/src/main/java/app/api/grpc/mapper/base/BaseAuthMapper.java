package app.api.grpc.mapper.base;

import app.application.cases.auth.base.BaseRegisterCommand;
import app.application.cases.auth.commands.ChangePasswordCommand;
import app.application.cases.auth.commands.LoginCommand;
import app.application.cases.auth.commands.ResetPasswordCommand;
import app.application.cases.auth.commands.ResetTokenCommand;
import app.application.cases.token.results.TokenPair;
import app.generated.*;
import com.google.protobuf.GeneratedMessage;

public interface BaseAuthMapper <D extends GeneratedMessage, R extends BaseRegisterCommand> {
    R fromRegisterDto(D dto);
    LoginCommand fromLoginDto(LoginRequest requestDto);
    ChangePasswordCommand fromChangePasswordDto(ChangePasswordRequest requestDto);
    ResetPasswordCommand fromResetPasswordDto(ResetPasswordRequest requestDto);
    ResetTokenCommand fromResetTokenDto(ResetTokenRequest requestDto);
    TokenPairResponse fromTokenDto(TokenPair dto);
}