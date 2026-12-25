package example.library.builder;

import java.util.List;
import java.util.UUID;

import example.library.api.ApiBook;
import example.library.api.ApiFormat;

public class ApiBookBuilder extends TestDataBuilder<ApiBook> {

    private ApiFormat format;

    public ApiBookBuilder format(ApiFormat format) {
        this.format = format;
        return this;
    }

    @Override
    public ApiBook build(Variant variant) {
        ApiBook book = new ApiBook();
        book.setId(UUID.randomUUID());
        book.setLibraryId(UUID.randomUUID());
        book.setTitle("The Hunting of the Snark");
        book.setAuthor(variant.optional(null, () -> "Lewis Carroll"));
        book.setFormat(variant.optional(format, () -> ApiFormat.HARDCOVER));
        book.setSubjects(variant.optional(null, () -> List.of("poetry", "nonsense")));
        return book;
    }
}
