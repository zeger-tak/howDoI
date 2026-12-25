package example.library.service;

import java.util.UUID;

import example.library.builder.BookBuilder;
import example.library.builder.TestDataBuilder;
import example.library.dto.Book;

class BookStoreTest extends AbstractStoreTest<Book, UUID> {

    @Override
    protected Store<Book, UUID> emptyStore() {
        return new BookStore();
    }

    @Override
    protected TestDataBuilder<Book> builder() {
        return new BookBuilder();
    }

    @Override
    protected Book withId(UUID id) {
        return new BookBuilder().id(id).full();
    }

    @Override
    protected UUID idOf(Book book) {
        return book.id();
    }
}
