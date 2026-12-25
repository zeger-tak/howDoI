package example.library.builder;

import static java.util.Objects.requireNonNullElse;

import java.util.List;
import java.util.UUID;

import example.library.api.ApiMember;

public class ApiMemberBuilder extends TestDataBuilder<ApiMember> {

    private String name;

    public ApiMemberBuilder name(String name) {
        this.name = name;
        return this;
    }

    @Override
    public ApiMember build(Variant variant) {
        ApiMember member = new ApiMember();
        member.setLibraryId(UUID.randomUUID());
        member.setCardNumber("card-" + UUID.randomUUID());
        member.setName(requireNonNullElse(name, "Dormouse"));
        member.setEmail(variant.optional(null, () -> "dormouse@example.com"));
        member.setLoans(variant.optional(null,
                () -> List.of(new ApiLoanBuilder().full(), new ApiLoanBuilder().full())));
        return member;
    }
}
