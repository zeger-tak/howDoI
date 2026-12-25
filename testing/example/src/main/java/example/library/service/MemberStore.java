package example.library.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import example.library.dto.Member;
import example.library.dto.MemberId;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public class MemberStore implements Store<Member, MemberId> {

    private Map<MemberId, Member> members = Map.of();

    @Override
    public void add(@Nonnull Member member) {
        addAll(List.of(member));
    }

    @Override
    public void addAll(@Nonnull List<Member> added) {
        Map<MemberId, Member> result = new HashMap<>(members);
        for (Member member : added) {
            if (result.putIfAbsent(member.id(), member) != null) {
                throw new IllegalStateException("Already a member: " + member.id());
            }
        }
        members = result;
    }

    @Nullable
    @Override
    public Member find(@Nonnull MemberId id) {
        return members.get(id);
    }

    /** In no particular order. */
    @Nonnull
    public List<Member> select(@Nonnull MemberSelector selector) {
        return members.values().stream().filter(selector::matches).toList();
    }
}
