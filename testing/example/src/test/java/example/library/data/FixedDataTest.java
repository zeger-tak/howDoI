package example.library.data;

import static example.library.helper.DataAssert.assertEveryFieldIsFilled;
import static example.library.helper.DataAssert.assertOnlyRequiredFieldsAreFilled;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import example.library.dto.Book;
import example.library.dto.Library;
import example.library.dto.Loan;
import example.library.dto.Member;

/** Checks that the data still is what its names and comments promise. */
class FixedDataTest {

    @Test
    void aliceHasOnlyRequiredFieldsAndTheHatterHasAll() {
        assertOnlyRequiredFieldsAreFilled(Wonderland.ALICE);
        assertEveryFieldIsFilled(Wonderland.MAD_HATTER);
    }

    @Test
    void humptyDumptyHasTheCardNumberOfAlice() {
        assertThat(LookingGlass.HUMPTY_DUMPTY.id().cardNumber()).isEqualTo(Wonderland.ALICE.id().cardNumber());
    }

    @Test
    void bothLibrariesHaveOneMemberWhoIsLate() {
        assertThat(Wonderland.MEMBERS).filteredOn(FixedDataTest::isLate).containsExactly(Wonderland.WHITE_RABBIT);
        assertThat(LookingGlass.MEMBERS).filteredOn(FixedDataTest::isLate).containsExactly(LookingGlass.HUMPTY_DUMPTY);
    }

    @Test
    void everythingBelongsToItsOwnLibrary() {
        assertBelongsTogether(Wonderland.LIBRARY, Wonderland.BOOKS, Wonderland.MEMBERS);
        assertBelongsTogether(LookingGlass.LIBRARY, LookingGlass.BOOKS, LookingGlass.MEMBERS);
    }

    /** Also fails for an id that is used twice, because the stores refuse it. */
    @Test
    void bothLibrariesAreLoaded() {
        FixedData data = FixedData.load();

        assertThat(Wonderland.MEMBERS).isNotEmpty().allMatch(member -> data.members().find(member.id()) != null);
        assertThat(LookingGlass.MEMBERS).isNotEmpty().allMatch(member -> data.members().find(member.id()) != null);
        assertThat(Wonderland.BOOKS).isNotEmpty().allMatch(book -> data.books().find(book.id()) != null);
        assertThat(LookingGlass.BOOKS).isNotEmpty().allMatch(book -> data.books().find(book.id()) != null);
    }

    /** Written out here, because the selector in the application is one of the things that the data has to test. */
    private static boolean isLate(Member member) {
        return member.loans().stream().anyMatch(loan -> loan.dueOn() != null && loan.dueOn().isBefore(Dates.TODAY));
    }

    private static void assertBelongsTogether(Library library, List<Book> books, List<Member> members) {
        List<UUID> bookIds = books.stream().map(Book::id).toList();

        assertThat(books).extracting(Book::libraryId).containsOnly(library.id());
        assertThat(members).extracting(member -> member.id().libraryId()).containsOnly(library.id());
        assertThat(members).flatExtracting(Member::loans).extracting(Loan.class::cast)
                .allSatisfy(loan -> assertThat(bookIds).contains(loan.bookId()));
    }
}
