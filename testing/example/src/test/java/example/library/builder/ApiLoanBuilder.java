package example.library.builder;

import java.time.LocalDate;
import java.util.UUID;

import example.library.api.ApiLoan;

public class ApiLoanBuilder extends TestDataBuilder<ApiLoan> {

    @Override
    public ApiLoan build(Variant variant) {
        LocalDate borrowedOn = LocalDate.of(2024, 5, 4);
        ApiLoan loan = new ApiLoan();
        loan.setBookId(UUID.randomUUID());
        loan.setBorrowedOn(borrowedOn);
        loan.setDueOn(variant.optional(null, () -> borrowedOn.plusWeeks(3)));
        return loan;
    }
}
