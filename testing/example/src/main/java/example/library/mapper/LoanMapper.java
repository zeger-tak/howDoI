package example.library.mapper;

import example.library.api.ApiLoan;
import example.library.dto.Loan;
import jakarta.annotation.Nonnull;

public class LoanMapper implements Mapper<ApiLoan, Loan> {

    @Nonnull
    @Override
    public Loan toDto(@Nonnull ApiLoan api) {
        return new Loan(api.getBookId(), api.getBorrowedOn(), api.getDueOn());
    }

    @Nonnull
    @Override
    public ApiLoan toApi(@Nonnull Loan dto) {
        ApiLoan api = new ApiLoan();
        api.setBookId(dto.bookId());
        api.setBorrowedOn(dto.borrowedOn());
        api.setDueOn(dto.dueOn());
        return api;
    }
}
