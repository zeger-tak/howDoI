package example.library.builder;

import java.util.List;
import java.util.UUID;

import example.library.dto.Book;
import example.library.dto.Format;

public class BookBuilder extends TestDataBuilder<Book> {

    @Override
    public Book build(Variant variant) {
        return new Book(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "The Hunting of the Snark",
                variant.optional(null, () -> "Lewis Carroll"),
                variant.optional(null, () -> Format.HARDCOVER),
                variant.list(List.of(), () -> "poetry"));
    }
}
