package example.library.data;

import example.library.service.BookStore;
import example.library.service.MemberStore;

/** Every store, filled with the fixed data of both libraries. */
public record FixedData(MemberStore members, BookStore books) {

    /** Without the second library, no test can see that a filter is missing. */
    public static FixedData load() {
        FixedData data = new FixedData(new MemberStore(), new BookStore());
        data.books.addAll(Wonderland.BOOKS);
        data.books.addAll(LookingGlass.BOOKS);
        data.members.addAll(Wonderland.MEMBERS);
        data.members.addAll(LookingGlass.MEMBERS);
        return data;
    }
}
