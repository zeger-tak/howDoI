package example.library.builder;

import static java.util.Objects.requireNonNullElse;
import static java.util.Objects.requireNonNullElseGet;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import example.library.dto.Loan;
import example.library.dto.Member;
import example.library.dto.MemberId;

public class MemberBuilder extends TestDataBuilder<Member> {

    private MemberId id;
    private String name;
    private String email;
    private final List<Loan> loans = new ArrayList<>();

    public MemberBuilder id(MemberId id) {
        this.id = id;
        return this;
    }

    public MemberBuilder name(String name) {
        this.name = name;
        return this;
    }

    public MemberBuilder email(String email) {
        this.email = email;
        return this;
    }

    public MemberBuilder addLoan(Loan loan) {
        loans.add(loan);
        return this;
    }

    @Override
    public Member build(Variant variant) {
        return new Member(
                requireNonNullElseGet(id, () -> new MemberId(UUID.randomUUID(), "card-" + UUID.randomUUID())),
                requireNonNullElse(name, "Dormouse"),
                variant.optional(email, () -> "dormouse@example.com"),
                variant.optional(null, () -> "Falls asleep in the reading room"),
                variant.list(loans, () -> new LoanBuilder().build(variant)));
    }
}
