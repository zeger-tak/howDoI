package example.library.builder;

import static example.library.builder.Variant.FULL;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import example.library.dto.Library;

public class LibraryBuilder extends TestDataBuilder<Library> {

    @Override
    public Library build(Variant variant) {
        return new Library(
                UUID.randomUUID(),
                "Wonderland",
                variant == FULL ? Set.of("English", "Jabberwocky") : Set.of("English"),
                variant == FULL ? Map.of(DayOfWeek.MONDAY, "10:00-18:00") : Map.of(),
                variant.list(List.of(), () -> "555-0100"));
    }
}
