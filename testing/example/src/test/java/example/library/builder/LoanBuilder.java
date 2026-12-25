package example.library.builder;

import static java.util.Objects.requireNonNullElse;
import static java.util.Objects.requireNonNullElseGet;

import java.time.LocalDate;
import java.util.UUID;

import example.library.dto.Loan;

public class LoanBuilder extends TestDataBuilder<Loan> {

    private UUID bookId;
    private LocalDate borrowedOn;
    private LocalDate dueOn;

    public LoanBuilder bookId(UUID bookId) {
        this.bookId = bookId;
        return this;
    }

    public LoanBuilder borrowedOn(LocalDate borrowedOn) {
        this.borrowedOn = borrowedOn;
        return this;
    }

    public LoanBuilder dueOn(LocalDate dueOn) {
        this.dueOn = dueOn;
        return this;
    }

    @Override
    public Loan build(Variant variant) {
        LocalDate borrowed = requireNonNullElse(borrowedOn, LocalDate.of(2024, 5, 4));
        return new Loan(
                requireNonNullElseGet(bookId, UUID::randomUUID),
                borrowed,
                variant.optional(dueOn, () -> borrowed.plusWeeks(3)));
    }
}
