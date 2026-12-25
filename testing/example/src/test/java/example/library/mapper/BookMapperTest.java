package example.library.mapper;

import static example.library.helper.DataAssert.assertSameData;
import static org.assertj.core.api.Assertions.assertThat;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import example.library.api.ApiBook;
import example.library.api.ApiFormat;
import example.library.builder.ApiBookBuilder;
import example.library.builder.BookBuilder;
import example.library.builder.TestDataBuilder;
import example.library.dto.Book;

class BookMapperTest extends AbstractRoundTripTest<ApiBook, Book> {

    @Override
    protected Mapper<ApiBook, Book> mapper() {
        return new BookMapper();
    }

    @Override
    protected TestDataBuilder<ApiBook> apiBuilder() {
        return new ApiBookBuilder();
    }

    @Override
    protected TestDataBuilder<Book> dtoBuilder() {
        return new BookBuilder();
    }

    @Override
    protected String[] optionalFieldsInApi() {
        return new String[] {"author", "format", "subjects"};
    }

    /** Swapped in both directions, two fields of the same type still survive the round trip. */
    @Test
    void fieldsOfTheSameTypeAreNotSwapped() {
        ApiBook api = apiBuilder().full();

        Book book = mapper().toDto(api);

        assertThat(book.id()).isEqualTo(api.getId());
        assertThat(book.libraryId()).isEqualTo(api.getLibraryId());
        assertThat(book.title()).isEqualTo(api.getTitle());
        assertThat(book.author()).isEqualTo(api.getAuthor());
    }

    @ParameterizedTest
    @EnumSource
    void everyFormatSurvivesTheRoundTrip(ApiFormat format) {
        ApiBook api = new ApiBookBuilder().format(format).minimal();

        assertSameData(api, mapper().toApi(mapper().toDto(api)));
    }

    @Test
    void bothTypesHaveTheSameFields() throws IntrospectionException {
        List<String> apiFields = Arrays.stream(
                        Introspector.getBeanInfo(ApiBook.class, Object.class).getPropertyDescriptors())
                .map(PropertyDescriptor::getName)
                .toList();

        assertThat(Book.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .containsExactlyInAnyOrderElementsOf(apiFields);
    }
}
