package example.library.dto;

import java.util.List;
import java.util.UUID;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public record Book(
        @Nonnull UUID id,
        @Nonnull UUID libraryId,
        @Nonnull String title,
        @Nullable String author,
        @Nullable Format format,
        @Nonnull List<String> subjects) {

    public Book {
        subjects = List.copyOf(subjects);
    }
}
