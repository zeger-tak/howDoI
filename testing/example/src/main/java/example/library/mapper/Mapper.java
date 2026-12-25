package example.library.mapper;

import java.util.List;

import jakarta.annotation.Nonnull;

/**
 * @param <A> the API model
 * @param <D> the DTO
 */
public interface Mapper<A, D> {

    @Nonnull
    D toDto(@Nonnull A api);

    @Nonnull
    A toApi(@Nonnull D dto);

    @Nonnull
    default List<D> toDtos(@Nonnull List<A> api) {
        return api.stream().map(this::toDto).toList();
    }

    @Nonnull
    default List<A> toApis(@Nonnull List<D> dtos) {
        return dtos.stream().map(this::toApi).toList();
    }
}
