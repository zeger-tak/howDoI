package example.library.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/** @param dueOn null for a loan without an end date */
public record Loan(@Nonnull UUID bookId, @Nonnull LocalDate borrowedOn, @Nullable LocalDate dueOn) {
}
