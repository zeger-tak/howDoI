package example.library.service;

import java.util.Comparator;
import java.util.List;

import example.library.api.ApiMember;
import example.library.dto.Member;
import example.library.mapper.MemberMapper;
import jakarta.annotation.Nonnull;
import tools.jackson.databind.json.JsonMapper;

/** Writes members as the JSON of the API. */
public class MemberExport {

    private final JsonMapper json = JsonMapper.builder().build();
    private final MemberMapper mapper = new MemberMapper();

    /** Sorted by library and card number, so that the same members always give the same JSON. */
    @Nonnull
    public String toJson(@Nonnull List<Member> members) {
        List<ApiMember> sorted = members.stream()
                .sorted(Comparator.comparing((Member member) -> member.id().libraryId())
                        .thenComparing(member -> member.id().cardNumber()))
                .map(mapper::toApi)
                .toList();
        return json.writerWithDefaultPrettyPrinter().writeValueAsString(sorted);
    }
}
