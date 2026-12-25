package example.library.service;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

import example.library.dto.Member;
import jakarta.annotation.Nonnull;

/** Selects the members that meet every condition that was added. Without any, it refuses to select. */
public class MemberSelector {

    private Predicate<Member> condition;

    /** Every member of every library. */
    @Nonnull
    public MemberSelector all() {
        return and(member -> true);
    }

    @Nonnull
    public MemberSelector libraryId(@Nonnull UUID libraryId) {
        Objects.requireNonNull(libraryId, "libraryId");
        return and(member -> member.id().libraryId().equals(libraryId));
    }

    @Nonnull
    public MemberSelector withoutEmail() {
        return and(member -> member.email() == null);
    }

    @Nonnull
    public MemberSelector withLoanDueBefore(@Nonnull LocalDate date) {
        Objects.requireNonNull(date, "date");
        return and(member -> member.loans().stream()
                .anyMatch(loan -> loan.dueOn() != null && loan.dueOn().isBefore(date)));
    }

    public boolean matches(@Nonnull Member member) {
        if (condition == null) {
            throw new IllegalStateException("No condition: call all() to select every member");
        }
        return condition.test(member);
    }

    private MemberSelector and(Predicate<Member> next) {
        condition = condition == null ? next : condition.and(next);
        return this;
    }
}
