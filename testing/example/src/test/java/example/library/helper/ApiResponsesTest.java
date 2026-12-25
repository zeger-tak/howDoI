package example.library.helper;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import example.library.http.ApiError;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.Response;

class ApiResponsesTest {

    @Test
    void statusAndMessageMustBothMatch() {
        ApiResponses.error(ApiError.UNKNOWN_PATH).validate(response(ApiError.UNKNOWN_PATH.status(), "Unknown path"));

        assertRefused(response(ApiError.INVALID_TOKEN.status(), "Unknown path"));
        assertRefused(response(ApiError.UNKNOWN_PATH.status(), "Unknown library"));
    }

    private static void assertRefused(Response response) {
        assertThatThrownBy(() -> ApiResponses.error(ApiError.UNKNOWN_PATH).validate(response))
                .isInstanceOf(AssertionError.class);
    }

    private static Response response(int status, String message) {
        return new ResponseBuilder()
                .setStatusCode(status)
                .setContentType("application/json")
                .setBody("{\"error\":\"%s\"}".formatted(message))
                .build();
    }
}
