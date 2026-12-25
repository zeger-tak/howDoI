package example.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import example.library.builder.LoanBuilder;
import example.library.builder.MemberBuilder;
import example.library.dto.Member;

class MemberSelectorTest {

    private static final LocalDate DUE = LocalDate.of(2024, 6, 1);

    @Test
    void everyConditionMustMatch() {
        Member member = new MemberBuilder().addLoan(new LoanBuilder().dueOn(DUE).minimal()).minimal();
        Member otherLibrary = new MemberBuilder().addLoan(new LoanBuilder().dueOn(DUE).minimal()).minimal();

        MemberSelector selector = new MemberSelector()
                .libraryId(member.id().libraryId())
                .withoutEmail()
                .withLoanDueBefore(DUE.plusDays(1));

        assertThat(selector.matches(member)).isTrue();
        assertThat(selector.matches(otherLibrary)).isFalse();
        assertThat(selector.matches(new MemberBuilder().id(member.id()).minimal())).isFalse();
        assertThat(selector.matches(new MemberMutator().email("alice@example.com").applyTo(member))).isFalse();
    }

    @Test
    void loanDueOnTheDateItselfIsNotBefore() {
        Member member = new MemberBuilder().addLoan(new LoanBuilder().dueOn(DUE).minimal()).minimal();

        assertThat(new MemberSelector().withLoanDueBefore(DUE).matches(member)).isFalse();
    }

    @Test
    void selectingEveryoneMustBeAskedFor() {
        Member member = new MemberBuilder().minimal();

        assertThat(new MemberSelector().all().matches(member)).isTrue();
        assertThatThrownBy(() -> new MemberSelector().matches(member)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void nullIsNotTheSameAsNoCondition() {
        assertThatThrownBy(() -> new MemberSelector().libraryId(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new MemberSelector().withLoanDueBefore(null)).isInstanceOf(NullPointerException.class);
    }
}
