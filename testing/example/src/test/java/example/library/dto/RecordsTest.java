package example.library.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import example.library.builder.LoanBuilder;
import example.library.builder.MemberBuilder;

/** Most of these change a collection after it went into a record: no other test notices that it makes no copy. */
class RecordsTest {

    @Test
    void member() {
        List<Loan> loans = new ArrayList<>();
        Member member = new Member(new MemberBuilder().minimal().id(), "Alice", null, null, loans);

        loans.add(new LoanBuilder().minimal());

        assertThat(member.loans()).isEmpty();
        assertThatThrownBy(() -> member.loans().add(new LoanBuilder().minimal()))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void book() {
        List<String> subjects = new ArrayList<>();
        Book book = new Book(UUID.randomUUID(), UUID.randomUUID(), "Jabberwocky", null, null, subjects);

        subjects.add("poetry");

        assertThat(book.subjects()).isEmpty();
    }

    @Test
    void library() {
        Set<String> languages = new HashSet<>(Set.of("English"));
        Map<DayOfWeek, String> openingHours = new HashMap<>();
        List<String> phoneNumbers = new ArrayList<>();
        Library library = new Library(UUID.randomUUID(), "Wonderland", languages, openingHours, phoneNumbers);

        languages.add("Jabberwocky");
        openingHours.put(DayOfWeek.MONDAY, "10:00-18:00");
        phoneNumbers.add("555-0100");

        assertThat(library.languages()).containsExactly("English");
        assertThat(library.openingHours()).isEmpty();
        assertThat(library.phoneNumbers()).isEmpty();
    }

    @Test
    void libraryNeedsLanguage() {
        assertThatThrownBy(() -> new Library(UUID.randomUUID(), "Wonderland", Set.of(), Map.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
