package example.library.http;

import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;

import jakarta.annotation.Nonnull;

/** Every error that the API can answer with. */
public enum ApiError {

    INVALID_TOKEN(HTTP_UNAUTHORIZED, "No valid token"),
    UNKNOWN_PARAMETER(HTTP_BAD_REQUEST, "Unknown parameter"),
    UNKNOWN_PATH(HTTP_NOT_FOUND, "Unknown path"),
    UNKNOWN_LIBRARY(HTTP_NOT_FOUND, "Unknown library");

    private final int status;
    private final String message;

    ApiError(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public int status() {
        return status;
    }

    @Nonnull
    public String message() {
        return message;
    }
}
