package example.library.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import example.library.api.ApiLoan;
import example.library.builder.ApiLoanBuilder;
import example.library.builder.LoanBuilder;
import example.library.builder.TestDataBuilder;
import example.library.dto.Loan;

class LoanMapperTest extends AbstractRoundTripTest<ApiLoan, Loan> {

    @Override
    protected Mapper<ApiLoan, Loan> mapper() {
        return new LoanMapper();
    }

    @Override
    protected TestDataBuilder<ApiLoan> apiBuilder() {
        return new ApiLoanBuilder();
    }

    @Override
    protected TestDataBuilder<Loan> dtoBuilder() {
        return new LoanBuilder();
    }

    @Override
    protected String[] optionalFieldsInApi() {
        return new String[] {"dueOn"};
    }

    @Test
    void fieldsOfTheSameTypeAreNotSwapped() {
        ApiLoan api = apiBuilder().full();

        Loan loan = mapper().toDto(api);

        assertThat(loan.borrowedOn()).isEqualTo(api.getBorrowedOn());
        assertThat(loan.dueOn()).isEqualTo(api.getDueOn());
    }
}
