package example.library.helper;

import static example.library.helper.DataAssert.assertEveryFieldIsFilled;
import static example.library.helper.DataAssert.assertOnlyRequiredFieldsAreFilled;
import static example.library.helper.DataAssert.assertSameData;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import example.library.api.ApiLibrary;
import example.library.api.ApiLoan;
import example.library.api.ApiMember;
import example.library.builder.ApiLibraryBuilder;
import example.library.builder.ApiLoanBuilder;
import example.library.builder.ApiMemberBuilder;
import example.library.builder.LoanBuilder;
import example.library.builder.MemberBuilder;
import example.library.dto.Library;
import example.library.dto.Member;
import example.library.dto.MemberId;
import example.library.service.MemberMutator;

class DataAssertTest {

    private static final UUID ID = UUID.randomUUID();

    @Test
    void nullEqualsEmpty() {
        ApiLibrary withNulls = new ApiLibrary(ID, "Wonderland");
        ApiLibrary withEmpties = new ApiLibrary(ID, "Wonderland");
        withEmpties.setLanguages(Set.of());
        withEmpties.setOpeningHours(Map.of());
        withEmpties.setPhoneNumbers(new String[0]);

        assertSameData(withNulls, withEmpties);
        assertSameData(withEmpties, withNulls);
    }

    @Test
    void nullDiffersFromFilled() {
        ApiLibrary withPhone = new ApiLibrary(ID, "Wonderland");
        withPhone.setPhoneNumbers(new String[] {"555-0100"});

        assertThatThrownBy(() -> assertSameData(new ApiLibrary(ID, "Wonderland"), withPhone))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("phoneNumbers");
    }

    @Test
    void ownEqualsOfTheClassIsIgnored() {
        record Visit(ApiLibrary library) {
        }
        ApiLibrary wonderland = new ApiLibrary(ID, "Wonderland");
        ApiLibrary lookingGlass = new ApiLibrary(ID, "Looking-Glass");

        assertThat(lookingGlass).isEqualTo(wonderland);
        assertThatThrownBy(() -> assertSameData(wonderland, lookingGlass))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("name");
        assertThatThrownBy(() -> assertSameData(new Visit(wonderland), new Visit(lookingGlass)))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("name");
    }

    @Test
    void elementsOfListsAreCompared() {
        ApiMember expected = new ApiMember();
        expected.setLoans(List.of(new ApiLoanBuilder().full()));
        ApiMember actual = new ApiMember();
        actual.setLoans(List.of(new ApiLoanBuilder().full()));

        assertThatThrownBy(() -> assertSameData(expected, actual))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("bookId");
    }

    @Test
    void nullIsFoundInNestedObject() {
        ApiLoan loan = new ApiLoanBuilder().full();
        ApiMember member = new ApiMemberBuilder().full();
        member.setLoans(List.of(loan));
        assertEveryFieldIsFilled(member);

        loan.setDueOn(null);
        assertThatThrownBy(() -> assertEveryFieldIsFilled(member))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("dueOn");
    }

    static Stream<Consumer<ApiLibrary>> makeOneFieldEmpty() {
        return Stream.of(
                library -> library.setLanguages(Set.of()),
                library -> library.setOpeningHours(Map.of()),
                library -> library.setPhoneNumbers(new String[0]));
    }

    @ParameterizedTest
    @MethodSource("makeOneFieldEmpty")
    void emptyFieldIsFound(Consumer<ApiLibrary> makeOneFieldEmpty) {
        ApiLibrary library = new ApiLibraryBuilder().full();
        assertEveryFieldIsFilled(library);

        makeOneFieldEmpty.accept(library);
        assertThatThrownBy(() -> assertEveryFieldIsFilled(library)).isInstanceOf(AssertionError.class);
    }

    @Test
    void missingRequiredFieldIsFoundInNestedRecord() {
        Member member = new MemberBuilder().id(new MemberId(ID, null)).minimal();

        assertThatThrownBy(() -> assertOnlyRequiredFieldsAreFilled(member))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("id.cardNumber is required");
    }

    @Test
    void exceptionsAreSkipped() {
        Member member = new MemberBuilder().id(new MemberId(ID, null)).email("alice@example.com").minimal();

        assertOnlyRequiredFieldsAreFilled(member, "id.cardNumber", "email");
        assertEveryFieldIsFilled(new MemberMutator().email(null).applyTo(new MemberBuilder().full()), "email");
        assertSameData(new ApiLibrary(ID, "Wonderland"), new ApiLibrary(ID, "Looking-Glass"), "name");
    }

    @Test
    void optionalFieldWithValueIsFound() {
        assertThatThrownBy(() -> assertOnlyRequiredFieldsAreFilled(
                new MemberBuilder().email("alice@example.com").minimal()))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("email is not required");
        assertThatThrownBy(() -> assertOnlyRequiredFieldsAreFilled(
                new MemberBuilder().addLoan(new LoanBuilder().minimal()).minimal()))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("loans is not required");
        assertThatThrownBy(() -> assertOnlyRequiredFieldsAreFilled(
                new Library(ID, "Wonderland", Set.of("English"), Map.of(DayOfWeek.MONDAY, "10:00-18:00"), List.of()),
                "languages"))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("openingHours is not required");
    }
}
