package example.library.api;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Stands in for a generated class of another kind: the required fields are in the only constructor,
 * and two objects with the same id are equal, whatever their other fields are.
 */
public class ApiLibrary {

    private final UUID id;
    private final String name;
    private Set<String> languages;
    private Map<DayOfWeek, String> openingHours;
    private String[] phoneNumbers;

    public ApiLibrary(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getLanguages() {
        return languages;
    }

    public void setLanguages(Set<String> languages) {
        this.languages = languages;
    }

    public Map<DayOfWeek, String> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(Map<DayOfWeek, String> openingHours) {
        this.openingHours = openingHours;
    }

    public String[] getPhoneNumbers() {
        return phoneNumbers;
    }

    public void setPhoneNumbers(String[] phoneNumbers) {
        this.phoneNumbers = phoneNumbers;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ApiLibrary library && id.equals(library.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "ApiLibrary[" + name + "]";
    }
}
