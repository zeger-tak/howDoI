package example.library.service;

import static example.library.data.Wonderland.WHITE_RABBIT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import example.library.builder.MemberBuilder;
import example.library.builder.TestDataBuilder;
import example.library.data.Dates;
import example.library.data.FixedData;
import example.library.data.Wonderland;
import example.library.dto.Member;
import example.library.dto.MemberId;

class MemberStoreTest extends AbstractStoreTest<Member, MemberId> {

    /** Shared by the tests below, which only read it. */
    private static final MemberStore FILLED_STORE = FixedData.load().members();

    @Override
    protected Store<Member, MemberId> emptyStore() {
        return new MemberStore();
    }

    @Override
    protected TestDataBuilder<Member> builder() {
        return new MemberBuilder();
    }

    @Override
    protected Member withId(MemberId id) {
        return new MemberBuilder().id(id).full();
    }

    @Override
    protected MemberId idOf(Member member) {
        return member.id();
    }

    @Test
    void membersOfOneLibrary() {
        MemberSelector selector = new MemberSelector().libraryId(Wonderland.LIBRARY.id());

        assertThat(FILLED_STORE.select(selector)).containsExactlyInAnyOrderElementsOf(Wonderland.MEMBERS);
    }

    @Test
    void membersWhoAreLate() {
        MemberSelector selector = new MemberSelector()
                .libraryId(Wonderland.LIBRARY.id())
                .withLoanDueBefore(Dates.TODAY);

        assertThat(FILLED_STORE.select(selector)).containsExactly(WHITE_RABBIT);
    }
}
