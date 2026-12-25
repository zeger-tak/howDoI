package example.library.mapper;

import java.util.List;
import java.util.Map;

import example.library.api.ApiLibrary;
import example.library.dto.Library;
import jakarta.annotation.Nonnull;

public class LibraryMapper implements Mapper<ApiLibrary, Library> {

    @Nonnull
    @Override
    public Library toDto(@Nonnull ApiLibrary api) {
        return new Library(
                api.getId(),
                api.getName(),
                api.getLanguages(),
                api.getOpeningHours() == null ? Map.of() : api.getOpeningHours(),
                api.getPhoneNumbers() == null ? List.of() : List.of(api.getPhoneNumbers()));
    }

    @Nonnull
    @Override
    public ApiLibrary toApi(@Nonnull Library dto) {
        ApiLibrary api = new ApiLibrary(dto.id(), dto.name());
        api.setLanguages(dto.languages());
        api.setOpeningHours(dto.openingHours());
        api.setPhoneNumbers(dto.phoneNumbers().toArray(String[]::new));
        return api;
    }
}
