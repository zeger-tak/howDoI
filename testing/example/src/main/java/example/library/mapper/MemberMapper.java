package example.library.mapper;

import java.util.List;

import example.library.api.ApiMember;
import example.library.dto.Member;
import example.library.dto.MemberId;
import jakarta.annotation.Nonnull;

public class MemberMapper implements Mapper<ApiMember, Member> {

    private final LoanMapper loanMapper = new LoanMapper();

    @Nonnull
    @Override
    public Member toDto(@Nonnull ApiMember api) {
        return new Member(
                new MemberId(api.getLibraryId(), api.getCardNumber()),
                api.getName(),
                api.getEmail(),
                null,
                api.getLoans() == null ? List.of() : loanMapper.toDtos(api.getLoans()));
    }

    @Nonnull
    @Override
    public ApiMember toApi(@Nonnull Member dto) {
        ApiMember api = new ApiMember();
        api.setLibraryId(dto.id().libraryId());
        api.setCardNumber(dto.id().cardNumber());
        api.setName(dto.name());
        api.setEmail(dto.email());
        api.setLoans(loanMapper.toApis(dto.loans()));
        return api;
    }
}
