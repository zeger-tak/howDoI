package example.library.helper;

import static example.library.helper.JsonReference.assertMatchesReference;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JsonReferenceTest {

    private static final String FILE = "reference-test.json";
    private static final Map<String, String> TOKENS = Map.of("{YESTERDAY}", "2024-05-04");
    private static final String SAME = """
            {"cards":[{"number":1},{"number":2}],"loans":[],"email":null,"since":"2024-05-04","name":"Alice"}""";

    @Test
    void layoutAndOrderOfFieldsDoNotMatter() {
        assertMatchesReference(FILE, SAME, TOKENS);
    }

    @ParameterizedTest(name = "{2}")
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            "Alice"       | "Dinah"         | /name: reference has "Alice", actual has "Dinah"
            "2024-05-04"  | "2024-05-05"    | /since: reference has "2024-05-04", actual has "2024-05-05"
            "email":null, | ``              | /email: reference has null, actual has nothing
            "email":null  | "email":""      | /email: reference has null, actual has ""
            "loans":[]    | "loans":null    | /loans: reference has [], actual has null
            {"number":2}  | {"number":"2"}  | /cards/1/number: reference has 2, actual has "2"
            {"number":2}] | {"number":2},3] | /cards/2: reference has nothing, actual has 3
            "name":       | "age":7,"name": | /age: reference has nothing, actual has 7
            "name":       | "cards/0/number":1,"name": | /"cards/0/number": reference has nothing, actual has 1
            """)
    void onlyTheDifferenceIsReported(String part, String replacement, String difference) {
        String different = SAME.replace(part, replacement);

        assertThatThrownBy(() -> assertMatchesReference(FILE, different, TOKENS))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("[\"" + difference + "\"]");
    }

    @Test
    void orderOfAnArrayMatters() {
        String swapped = SAME.replace("{\"number\":1},{\"number\":2}", "{\"number\":2},{\"number\":1}");

        assertThatThrownBy(() -> assertMatchesReference(FILE, swapped, TOKENS)).isInstanceOf(AssertionError.class);
    }

    @Test
    void objectIsNotAnArray() {
        String object = SAME.replace("[{\"number\":1},{\"number\":2}]", "{\"0\":{\"number\":1},\"1\":{\"number\":2}}");

        assertThatThrownBy(() -> assertMatchesReference(FILE, object, TOKENS)).isInstanceOf(AssertionError.class);
    }

    @Test
    void missingReferenceFailsAndLeavesTheOutput() {
        assertThatThrownBy(() -> assertMatchesReference("does-not-exist.json", SAME, TOKENS))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("No reference/does-not-exist.json");
        assertThat(JsonReference.OUTPUT.resolve("does-not-exist.json")).hasContent(SAME);
    }
}
