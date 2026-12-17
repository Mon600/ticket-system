package app.api.grpc.testutil;

import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;


/**
 * Простой StreamObserver для тестов: записывает ответы, ошибки и факт завершения вызова,
 * чтобы их можно было проверить ассертами вместо verify(...) на моках.
 */
public final class RecordingStreamObserver<T> implements StreamObserver<T> {

    private final List<T> values = new ArrayList<>();
    private Throwable error;
    private boolean completed;

    @Override
    public void onNext(T value) {
        values.add(value);
    }

    @Override
    public void onError(Throwable t) {
        error = t;
    }

    @Override
    public void onCompleted() {
        completed = true;
    }

    public List<T> getValues() {
        return values;
    }

    public Throwable getError() {
        return error;
    }

    public boolean isCompleted() {
        return completed;
    }

    /** Единственный ответ вызова (падает, если ответов не ровно один). */
    public T single() {
        assertThat(values).hasSize(1);
        return values.get(0);
    }

    /** Вызов завершился успешно: без ошибки и с onCompleted(). */
    public void assertCompletedSuccessfully() {
        assertThat(error).isNull();
        assertThat(completed).isTrue();
    }
}