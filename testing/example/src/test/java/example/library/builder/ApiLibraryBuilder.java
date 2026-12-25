package example.library.builder;

import static example.library.builder.Variant.FULL;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import example.library.api.ApiLibrary;

public class ApiLibraryBuilder extends TestDataBuilder<ApiLibrary> {

    @Override
    public ApiLibrary build(Variant variant) {
        ApiLibrary library = new ApiLibrary(UUID.randomUUID(), "Wonderland");
        library.setLanguages(variant == FULL ? Set.of("English", "Jabberwocky") : Set.of("English"));
        library.setOpeningHours(variant.optional(null,
                () -> Map.of(DayOfWeek.MONDAY, "10:00-18:00", DayOfWeek.FRIDAY, "10:00-17:00")));
        library.setPhoneNumbers(variant.optional(null, () -> new String[] {"555-0100", "555-0101"}));
        return library;
    }
}
