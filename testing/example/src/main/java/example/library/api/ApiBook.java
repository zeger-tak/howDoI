package example.library.api;

import java.util.List;
import java.util.UUID;

/** Stands in for a class generated from an API description: mutable, and every field can be null. */
public class ApiBook {

    private UUID id;
    private UUID libraryId;
    private String title;
    private String author;
    private ApiFormat format;
    private List<String> subjects;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getLibraryId() {
        return libraryId;
    }

    public void setLibraryId(UUID libraryId) {
        this.libraryId = libraryId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public ApiFormat getFormat() {
        return format;
    }

    public void setFormat(ApiFormat format) {
        this.format = format;
    }

    public List<String> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = subjects;
    }
}
