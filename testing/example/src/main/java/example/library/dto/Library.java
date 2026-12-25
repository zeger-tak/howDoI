package example.library.dto;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.annotation.Nonnull;

/**
 * @param languages at least one
 * @param phoneNumbers a list and not an array: an array can always be changed, and is only equal to itself
 */
public record Library(
        @Nonnull UUID id,
        @Nonnull String name,
        @Nonnull Set<String> languages,
        @Nonnull Map<DayOfWeek, String> openingHours,
        @Nonnull List<String> phoneNumbers) {

    public Library {
        languages = Set.copyOf(languages);
        if (languages.isEmpty()) {
            throw new IllegalArgumentException("A library needs at least one language");
        }
        openingHours = Map.copyOf(openingHours);
        phoneNumbers = List.copyOf(phoneNumbers);
    }
}
