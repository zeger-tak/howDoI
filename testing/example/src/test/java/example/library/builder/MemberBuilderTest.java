package example.library.builder;

import static example.library.helper.DataAssert.assertEveryFieldIsFilled;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import example.library.dto.Member;

class MemberBuilderTest {

    @Test
    void minimalHasOnlyRequiredFields() {
        Member member = new MemberBuilder().minimal();

        assertThat(member.email()).isNull();
        assertThat(member.loans()).isEmpty();
    }

    @Test
    void fullHasEveryField() {
        assertEveryFieldIsFilled(new MemberBuilder().full());
    }

    @Test
    void valueOfTheTestWins() {
        assertThat(new MemberBuilder().name("Alice").minimal().name()).isEqualTo("Alice");
        assertThat(new MemberBuilder().name("Alice").full().name()).isEqualTo("Alice");
    }

    @Test
    void idsAreUnique() {
        assertThat(new MemberBuilder().minimal().id()).isNotEqualTo(new MemberBuilder().minimal().id());
    }
}
