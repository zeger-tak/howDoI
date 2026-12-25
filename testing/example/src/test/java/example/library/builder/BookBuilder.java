package example.library.builder;

import static java.util.Objects.requireNonNullElse;
import static java.util.Objects.requireNonNullElseGet;

import java.util.List;
import java.util.UUID;

import example.library.dto.Book;
import example.library.dto.Format;

public class BookBuilder extends TestDataBuilder<Book> {

    private UUID id;
    private UUID libraryId;
    private String title;

    public BookBuilder id(UUID id) {
        this.id = id;
        return this;
    }

    public BookBuilder libraryId(UUID libraryId) {
        this.libraryId = libraryId;
        return this;
    }

    public BookBuilder title(String title) {
        this.title = title;
        return this;
    }

    @Override
    public Book build(Variant variant) {
        return new Book(
                requireNonNullElseGet(id, UUID::randomUUID),
                requireNonNullElseGet(libraryId, UUID::randomUUID),
                requireNonNullElse(title, "The Hunting of the Snark"),
                variant.optional(null, () -> "Lewis Carroll"),
                variant.optional(null, () -> Format.HARDCOVER),
                variant.list(List.of(), () -> "poetry"));
    }
}
