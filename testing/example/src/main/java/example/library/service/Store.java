package example.library.service;

import java.util.List;
import java.util.NoSuchElementException;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/** The rules that every store follows. AbstractStoreTest has a test for each of them. */
public interface Store<T, I> {

    /** @throws IllegalStateException when there already is an object with the same id; that object stays as it is */
    void add(@Nonnull T object);

    /** Adds all of them, or none when one is refused. */
    void addAll(@Nonnull List<T> objects);

    /** @return null when there is no such object */
    @Nullable
    T find(@Nonnull I id);

    @Nonnull
    default T get(@Nonnull I id) {
        T object = find(id);
        if (object == null) {
            throw new NoSuchElementException("Not found: " + id);
        }
        return object;
    }
}
