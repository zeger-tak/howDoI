package example.library.dto;

import java.util.UUID;

import jakarta.annotation.Nonnull;

/** A card number is only unique within one library. */
public record MemberId(@Nonnull UUID libraryId, @Nonnull String cardNumber) {
}
