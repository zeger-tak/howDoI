package example.library.mapper;

import static example.library.helper.DataAssert.assertEveryFieldIsFilled;
import static example.library.helper.DataAssert.assertOnlyRequiredFieldsAreFilled;
import static example.library.helper.DataAssert.assertSameData;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import example.library.builder.TestDataBuilder;
import example.library.builder.Variant;

/** Maps an object to the other type and back, from both sides, and expects the same object. */
abstract class AbstractRoundTripTest<A, D extends Record> {

    private static final String[] NONE = {};

    protected abstract Mapper<A, D> mapper();

    protected abstract TestDataBuilder<A> apiBuilder();

    protected abstract TestDataBuilder<D> dtoBuilder();

    /** Fields that the DTO does not have. Assert in the subclass what the mapper does with them. */
    protected String[] fieldsOnlyInApi() {
        return NONE;
    }

    /** Fields that the API does not have. Assert in the subclass what the mapper does with them. */
    protected String[] fieldsOnlyInDto() {
        return NONE;
    }

    /** Fields that a minimal API object leaves null. The API classes do not say which ones are optional. */
    protected abstract String[] optionalFieldsInApi();

    /** Optional fields that a valid minimal DTO needs, because of a rule that is not in the type. */
    protected String[] optionalFieldsFilledInMinimal() {
        return NONE;
    }

    /** Fields that a valid full object cannot have, because they exclude another field. */
    protected String[] fieldsEmptyInFull() {
        return NONE;
    }

    @ParameterizedTest
    @EnumSource
    void roundTripFromApi(Variant variant) {
        A api = apiBuilder().build(variant);

        assertSameData(api, mapper().toApi(mapper().toDto(api)), fieldsOnlyInApi());
    }

    /** Finds a field that only the DTO has. */
    @ParameterizedTest
    @EnumSource
    void roundTripFromDto(Variant variant) {
        D dto = dtoBuilder().build(variant);

        assertSameData(dto, mapper().toDto(mapper().toApi(dto)), fieldsOnlyInDto());
    }

    @Test
    void roundTripOfList() {
        List<A> api = List.of(apiBuilder().minimal(), apiBuilder().full());

        assertSameData(api, mapper().toApis(mapper().toDtos(api)), fieldsOnlyInApi());
    }

    /** Without this, a field that is in neither the builder nor the mapper compares null with null. */
    @Test
    void fullObjectsHaveNoEmptyFields() {
        assertEveryFieldIsFilled(apiBuilder().full(), fieldsEmptyInFull());
        assertEveryFieldIsFilled(dtoBuilder().full(), fieldsEmptyInFull());
    }

    @Test
    void minimalObjectsHaveOnlyRequiredFields() {
        assertThat(apiBuilder().minimal()).extracting(optionalFieldsInApi()).allMatch(Objects::isNull);
        assertEveryFieldIsFilled(apiBuilder().minimal(), optionalFieldsInApi());
        assertOnlyRequiredFieldsAreFilled(dtoBuilder().minimal(), optionalFieldsFilledInMinimal());
        assertOnlyRequiredFieldsAreFilled(mapper().toDto(apiBuilder().minimal()), optionalFieldsFilledInMinimal());
    }
}
