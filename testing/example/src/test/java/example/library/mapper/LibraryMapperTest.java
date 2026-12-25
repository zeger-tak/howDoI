package example.library.mapper;

import example.library.api.ApiLibrary;
import example.library.builder.ApiLibraryBuilder;
import example.library.builder.LibraryBuilder;
import example.library.builder.TestDataBuilder;
import example.library.dto.Library;

class LibraryMapperTest extends AbstractRoundTripTest<ApiLibrary, Library> {

    @Override
    protected Mapper<ApiLibrary, Library> mapper() {
        return new LibraryMapper();
    }

    @Override
    protected TestDataBuilder<ApiLibrary> apiBuilder() {
        return new ApiLibraryBuilder();
    }

    @Override
    protected TestDataBuilder<Library> dtoBuilder() {
        return new LibraryBuilder();
    }

    @Override
    protected String[] optionalFieldsInApi() {
        return new String[] {"openingHours", "phoneNumbers"};
    }

    /** A library needs at least one language. The type only says that the set is not null. */
    @Override
    protected String[] optionalFieldsFilledInMinimal() {
        return new String[] {"languages"};
    }
}
