package example.library.dto;

import java.util.List;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/** @param note for the librarians only, so the API does not have it */
public record Member(
        @Nonnull MemberId id,
        @Nonnull String name,
        @Nullable String email,
        @Nullable String note,
        @Nonnull List<Loan> loans) {

    public Member {
        loans = List.copyOf(loans);
    }
}
