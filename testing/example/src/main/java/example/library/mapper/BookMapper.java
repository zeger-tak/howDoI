package example.library.mapper;

import java.util.List;

import example.library.api.ApiBook;
import example.library.api.ApiFormat;
import example.library.dto.Book;
import example.library.dto.Format;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public class BookMapper implements Mapper<ApiBook, Book> {

    @Nonnull
    @Override
    public Book toDto(@Nonnull ApiBook api) {
        return new Book(
                api.getId(),
                api.getLibraryId(),
                api.getTitle(),
                api.getAuthor(),
                toDto(api.getFormat()),
                api.getSubjects() == null ? List.of() : api.getSubjects());
    }

    @Nonnull
    @Override
    public ApiBook toApi(@Nonnull Book dto) {
        ApiBook api = new ApiBook();
        api.setId(dto.id());
        api.setLibraryId(dto.libraryId());
        api.setTitle(dto.title());
        api.setAuthor(dto.author());
        api.setFormat(toApi(dto.format()));
        api.setSubjects(dto.subjects());
        return api;
    }

    @Nullable
    private static Format toDto(@Nullable ApiFormat api) {
        return switch (api) {
            case null -> null;
            case HARDCOVER -> Format.HARDCOVER;
            case PAPERBACK -> Format.PAPERBACK;
            case AUDIO -> Format.AUDIO_BOOK;
        };
    }

    @Nullable
    private static ApiFormat toApi(@Nullable Format dto) {
        return switch (dto) {
            case null -> null;
            case HARDCOVER -> ApiFormat.HARDCOVER;
            case PAPERBACK -> ApiFormat.PAPERBACK;
            case AUDIO_BOOK -> ApiFormat.AUDIO;
        };
    }
}
