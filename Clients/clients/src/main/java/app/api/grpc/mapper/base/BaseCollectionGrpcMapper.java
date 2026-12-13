package app.api.grpc.mapper.base;

import com.google.protobuf.GeneratedMessage;

import java.util.List;

/**
 *
 * @param <T> - Type of element application collection
 * @param <R> - Grpc collection response
 * @param <E> - Type of element grpc collection
 */

public interface BaseCollectionGrpcMapper <T extends Record, R extends GeneratedMessage, E extends GeneratedMessage>{
    R toProto(List<T> result);

    E toResponse(T elem);

    List<E> toResponseList(List<T> result);
}