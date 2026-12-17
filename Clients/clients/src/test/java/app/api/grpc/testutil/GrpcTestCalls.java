package app.api.grpc.testutil;

import io.grpc.Attributes;
import io.grpc.Grpc;
import io.grpc.MethodDescriptor;
import io.grpc.ServerCall;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;

/**
 * Фабрика мок-объектов ServerCall с настоящим MethodDescriptor:
 * интерсепторы читают только fullMethodName и attributes, поэтому этого достаточно.
 */
public final class GrpcTestCalls {

    private GrpcTestCalls() {
    }

    /** Мок unary-вызова метода с заданным полным именем ("Service/Method") и пустыми атрибутами. */
    public static ServerCall<Object, Object> unaryCall(String fullMethodName) {
        return unaryCall(fullMethodName, Attributes.EMPTY);
    }

    /** Мок unary-вызова с заданными атрибутами (например, remote-адресом). */
    @SuppressWarnings("unchecked")
    public static ServerCall<Object, Object> unaryCall(String fullMethodName, Attributes attributes) {
        MethodDescriptor<Object, Object> descriptor = MethodDescriptor.<Object, Object>newBuilder()
                .setType(MethodDescriptor.MethodType.UNARY)
                .setFullMethodName(fullMethodName)
                .setRequestMarshaller(new NoopMarshaller())
                .setResponseMarshaller(new NoopMarshaller())
                .build();

        ServerCall<Object, Object> call = Mockito.mock(ServerCall.class);
        Mockito.when(call.getMethodDescriptor()).thenReturn(descriptor);
        Mockito.when(call.getAttributes()).thenReturn(attributes);
        return call;
    }

    /** Атрибуты с адресом клиента (как их кладёт транспорт). */
    public static Attributes remoteAddress(String ip) {
        return Attributes.newBuilder()
                .set(Grpc.TRANSPORT_ATTR_REMOTE_ADDR, new InetSocketAddress(ip, 12345))
                .build();
    }

    /** Маршаллер-заглушка: интерсепторам не нужно ничего сериализовать. */
    private static final class NoopMarshaller implements MethodDescriptor.Marshaller<Object> {
        @Override
        public InputStream stream(Object value) {
            return new ByteArrayInputStream(new byte[0]);
        }

        @Override
        public Object parse(InputStream stream) {
            return new Object();
        }
    }
}