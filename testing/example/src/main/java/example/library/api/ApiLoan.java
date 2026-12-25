package example.library.api;

import java.time.LocalDate;
import java.util.UUID;

/** Stands in for a class generated from an API description: mutable, and every field can be null. */
public class ApiLoan {

    private UUID bookId;
    private LocalDate borrowedOn;
    private LocalDate dueOn;

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public void setBorrowedOn(LocalDate borrowedOn) {
        this.borrowedOn = borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public void setDueOn(LocalDate dueOn) {
        this.dueOn = dueOn;
    }
}
