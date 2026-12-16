package app.api.grpc.mapper.base;


/**
 *
 * @param <ReqT> - RequestType
 * @param <ComT> - CommandType
 */
public interface BaseRegisterGrpcMapper<ReqT, ComT> {
    ComT fromRegisterDto(ReqT dto);
}