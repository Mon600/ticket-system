package app.api.grpc.interceptor.exception;

public class NoHeaderException extends RuntimeException {
    public NoHeaderException(String message) {
        super(message);
    }
}