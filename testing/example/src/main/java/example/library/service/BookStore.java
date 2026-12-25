package example.library.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import example.library.dto.Book;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public class BookStore implements Store<Book, UUID> {

    private final List<Book> books = new ArrayList<>();

    @Override
    public void add(@Nonnull Book book) {
        if (find(book.id()) != null) {
            throw new IllegalStateException("Already in the store: " + book.id());
        }
        books.add(book);
    }

    @Override
    public void addAll(@Nonnull List<Book> added) {
        Set<UUID> ids = new HashSet<>();
        for (Book book : added) {
            if (find(book.id()) != null || !ids.add(book.id())) {
                throw new IllegalStateException("Already in the store: " + book.id());
            }
        }
        books.addAll(added);
    }

    @Nullable
    @Override
    public Book find(@Nonnull UUID id) {
        return books.stream().filter(book -> book.id().equals(id)).findFirst().orElse(null);
    }
}
