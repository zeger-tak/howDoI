package example.library.helper;

import static org.hamcrest.Matchers.equalTo;

import example.library.http.ApiError;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import jakarta.annotation.Nonnull;

/** What a test expects of a response, for {@code then().spec(...)}. */
public final class ApiResponses {

    private ApiResponses() {
    }

    /** The status and the message. The status alone does not say which error it was. */
    @Nonnull
    public static ResponseSpecification error(@Nonnull ApiError error) {
        return new ResponseSpecBuilder()
                .expectStatusCode(error.status())
                .expectBody("error", equalTo(error.message()))
                .build();
    }
}
