package example.library.api;

import java.util.List;
import java.util.UUID;

/** Stands in for a class generated from an API description: mutable, and every field can be null. */
public class ApiMember {

    private UUID libraryId;
    private String cardNumber;
    private String name;
    private String email;
    private List<ApiLoan> loans;

    public UUID getLibraryId() {
        return libraryId;
    }

    public void setLibraryId(UUID libraryId) {
        this.libraryId = libraryId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<ApiLoan> getLoans() {
        return loans;
    }

    public void setLoans(List<ApiLoan> loans) {
        this.loans = loans;
    }
}
