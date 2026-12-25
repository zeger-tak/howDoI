package example.library.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class ApiErrorTest {

    /** Written out on purpose: callers depend on these values, so a change here needs a decision. */
    @Test
    void errorsAreWhatCallersExpect() {
        Map<String, String> errors = Stream.of(ApiError.values())
                .collect(Collectors.toMap(ApiError::name, error -> error.status() + " " + error.message()));

        assertThat(errors).containsExactlyInAnyOrderEntriesOf(Map.of(
                "INVALID_TOKEN", "401 No valid token",
                "UNKNOWN_PARAMETER", "400 Unknown parameter",
                "UNKNOWN_PATH", "404 Unknown path",
                "UNKNOWN_LIBRARY", "404 Unknown library"));
    }
}
