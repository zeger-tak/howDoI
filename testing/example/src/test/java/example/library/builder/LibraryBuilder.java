package example.library.builder;

import static example.library.builder.Variant.FULL;
import static java.util.Objects.requireNonNullElse;
import static java.util.Objects.requireNonNullElseGet;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import example.library.dto.Library;

public class LibraryBuilder extends TestDataBuilder<Library> {

    private UUID id;
    private String name;

    public LibraryBuilder id(UUID id) {
        this.id = id;
        return this;
    }

    public LibraryBuilder name(String name) {
        this.name = name;
        return this;
    }

    @Override
    public Library build(Variant variant) {
        return new Library(
                requireNonNullElseGet(id, UUID::randomUUID),
                requireNonNullElse(name, "Wonderland"),
                variant == FULL ? Set.of("English", "Jabberwocky") : Set.of("English"),
                variant == FULL ? Map.of(DayOfWeek.MONDAY, "10:00-18:00") : Map.of(),
                variant.list(List.of(), () -> "555-0100"));
    }
}
