package example.library.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import example.library.builder.MemberBuilder;
import example.library.dto.Member;

class MemberMutatorTest {

    private final Member member = new MemberBuilder().name("Alice").email("alice@example.com").full();

    @Test
    void changesOnlyWhatWasCalled() {
        Member changed = new MemberMutator().name("Queen Alice").applyTo(member);

        assertThat(changed).isEqualTo(
                new Member(member.id(), "Queen Alice", "alice@example.com", member.note(), member.loans()));
    }

    @Test
    void nullRemovesTheValue() {
        Member changed = new MemberMutator().name("Queen Alice").email(null).applyTo(member);

        assertThat(changed).isEqualTo(new Member(member.id(), "Queen Alice", null, member.note(), member.loans()));
    }
}
