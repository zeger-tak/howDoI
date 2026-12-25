package example.library.service;

import java.util.function.UnaryOperator;

import example.library.dto.Member;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/** Changes only the fields that were called, and leaves the others as they are. */
public class MemberMutator {

    private UnaryOperator<Member> change = member -> member;

    @Nonnull
    public MemberMutator name(@Nonnull String name) {
        return and(member -> new Member(member.id(), name, member.email(), member.note(), member.loans()));
    }

    /** @param email null removes the address */
    @Nonnull
    public MemberMutator email(@Nullable String email) {
        return and(member -> new Member(member.id(), member.name(), email, member.note(), member.loans()));
    }

    @Nonnull
    public Member applyTo(@Nonnull Member member) {
        return change.apply(member);
    }

    private MemberMutator and(UnaryOperator<Member> next) {
        UnaryOperator<Member> previous = change;
        change = member -> next.apply(previous.apply(member));
        return this;
    }
}
