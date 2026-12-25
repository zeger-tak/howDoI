package example.library.data;

import java.util.List;
import java.util.UUID;

import example.library.builder.BookBuilder;
import example.library.builder.LibraryBuilder;
import example.library.builder.LoanBuilder;
import example.library.builder.MemberBuilder;
import example.library.dto.Book;
import example.library.dto.Library;
import example.library.dto.Member;
import example.library.dto.MemberId;

/** The other library. A test for Wonderland that returns something of this one has lost its filter. */
public final class LookingGlass {

    public static final Library LIBRARY = new LibraryBuilder()
            .id(UUID.fromString("a11ce000-0000-4000-8000-000000000002"))
            .name("Looking-Glass")
            .minimal();

    public static final Book THE_WALRUS_AND_THE_CARPENTER = new BookBuilder()
            .id(UUID.fromString("b0010000-0000-4000-8000-000000000003"))
            .libraryId(LIBRARY.id())
            .title("The Walrus and the Carpenter")
            .minimal();

    /** Is late, like the White Rabbit, and has the same card number as Alice. */
    public static final Member HUMPTY_DUMPTY = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-1"))
            .name("Humpty Dumpty")
            .addLoan(new LoanBuilder()
                    .bookId(THE_WALRUS_AND_THE_CARPENTER.id())
                    .borrowedOn(Dates.LAST_MONTH)
                    .dueOn(Dates.YESTERDAY)
                    .full())
            .minimal();

    public static final List<Book> BOOKS = List.of(THE_WALRUS_AND_THE_CARPENTER);
    public static final List<Member> MEMBERS = List.of(HUMPTY_DUMPTY);

    private LookingGlass() {
    }
}
