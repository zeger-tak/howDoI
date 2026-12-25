package example.library.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import example.library.api.ApiMember;
import example.library.builder.ApiMemberBuilder;
import example.library.builder.MemberBuilder;
import example.library.builder.TestDataBuilder;
import example.library.dto.Member;

class MemberMapperTest extends AbstractRoundTripTest<ApiMember, Member> {

    @Override
    protected Mapper<ApiMember, Member> mapper() {
        return new MemberMapper();
    }

    @Override
    protected TestDataBuilder<ApiMember> apiBuilder() {
        return new ApiMemberBuilder();
    }

    @Override
    protected TestDataBuilder<Member> dtoBuilder() {
        return new MemberBuilder();
    }

    @Override
    protected String[] optionalFieldsInApi() {
        return new String[] {"email", "loans"};
    }

    @Override
    protected String[] fieldsOnlyInDto() {
        return new String[] {"note"};
    }

    @Test
    void noteIsNotKnownToTheApi() {
        assertThat(mapper().toDto(apiBuilder().full()).note()).isNull();
    }

    @Test
    void fieldsOfTheSameTypeAreNotSwapped() {
        ApiMember api = apiBuilder().full();

        Member member = mapper().toDto(api);

        assertThat(member.id().cardNumber()).isEqualTo(api.getCardNumber());
        assertThat(member.name()).isEqualTo(api.getName());
        assertThat(member.email()).isEqualTo(api.getEmail());
    }
}
