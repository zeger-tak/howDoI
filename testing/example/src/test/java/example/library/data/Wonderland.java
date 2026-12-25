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

/** The large library, with a member for every situation. */
public final class Wonderland {

    public static final Library LIBRARY = new LibraryBuilder()
            .id(UUID.fromString("a11ce000-0000-4000-8000-000000000001"))
            .name("Wonderland")
            .full();

    public static final Book JABBERWOCKY = new BookBuilder()
            .id(UUID.fromString("b0010000-0000-4000-8000-000000000001"))
            .libraryId(LIBRARY.id())
            .title("Jabberwocky")
            .full();

    public static final Book THE_HUNTING_OF_THE_SNARK = new BookBuilder()
            .id(UUID.fromString("b0010000-0000-4000-8000-000000000002"))
            .libraryId(LIBRARY.id())
            .title("The Hunting of the Snark")
            .minimal();

    /** Only the required fields. */
    public static final Member ALICE = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-1"))
            .name("Alice")
            .minimal();

    /** Every field, and a loan that is on time. */
    public static final Member MAD_HATTER = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-2"))
            .name("Mad Hatter")
            .email("hatter@example.com")
            .addLoan(new LoanBuilder()
                    .bookId(JABBERWOCKY.id())
                    .borrowedOn(Dates.YESTERDAY)
                    .dueOn(Dates.NEXT_WEEK)
                    .full())
            .full();

    /** Is late. */
    public static final Member WHITE_RABBIT = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-3"))
            .name("White Rabbit")
            .addLoan(new LoanBuilder()
                    .bookId(THE_HUNTING_OF_THE_SNARK.id())
                    .borrowedOn(Dates.LAST_MONTH)
                    .dueOn(Dates.YESTERDAY)
                    .full())
            .minimal();

    /** Has a loan without an end date, which can never be late. */
    public static final Member CHESHIRE_CAT = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-4"))
            .name("Cheshire Cat")
            .addLoan(new LoanBuilder()
                    .bookId(THE_HUNTING_OF_THE_SNARK.id())
                    .borrowedOn(Dates.LAST_MONTH)
                    .minimal())
            .minimal();

    public static final List<Book> BOOKS = List.of(JABBERWOCKY, THE_HUNTING_OF_THE_SNARK);
    public static final List<Member> MEMBERS = List.of(ALICE, MAD_HATTER, WHITE_RABBIT, CHESHIRE_CAT);

    private Wonderland() {
    }
}
