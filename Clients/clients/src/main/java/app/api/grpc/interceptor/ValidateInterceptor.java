package app.api.grpc.interceptor;

import build.buf.protovalidate.ValidationResult;
import build.buf.protovalidate.Validator;
import build.buf.protovalidate.ValidatorFactory;
import build.buf.protovalidate.exceptions.ValidationException;
import com.google.protobuf.Message;
import io.grpc.*;
import org.springframework.core.annotation.Order;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;

@Component
@GlobalServerInterceptor
@Order(2)
public class ValidateInterceptor implements ServerInterceptor {
    private final Validator validator = ValidatorFactory.newBuilder().build();

    @Override
    public <ReqT, RespT>ServerCall.Listener<ReqT> interceptCall(
        ServerCall<ReqT, RespT> call,
        Metadata headers,
        ServerCallHandler<ReqT, RespT> next) {
        ServerCall.Listener<ReqT> delegate = next.startCall(call, headers);

        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT>(delegate) {
            private boolean aborted = false;

            @Override
            public void onMessage(ReqT message) {
                if (aborted) {
                    return;
                }
                if (message instanceof Message protoMessage) {
                    try {
                        ValidationResult result = validator.validate(protoMessage);
                        if (!result.isSuccess()) {
                            abortCall(call, Status.INVALID_ARGUMENT, "Incorrect data. Check data and try again");
                            return;
                        }
                    } catch (ValidationException | StatusRuntimeException e) {
                        String errorMessage = "Проверьте корректность данных";
                        if (e instanceof ValidationException) {
                            errorMessage = e.getMessage();
                        }
                        abortCall(call, Status.INVALID_ARGUMENT, errorMessage);
                        return;
                    }
                    catch (Exception e) {
                        abortCall(call, Status.INTERNAL, "Internal error");
                        return;
                    }
                }
                super.onMessage(message);
            }

            @Override
            public void onHalfClose() {
                if (!aborted) {
                    super.onHalfClose();
                }
            }

            private void abortCall(ServerCall<ReqT, RespT> call, Status status, String message) {
                aborted = true;
                call.close(
                        status.withDescription(message),
                        new Metadata()
                );
            }
        };
    }
}