package example.library.http;

import static java.net.HttpURLConnection.HTTP_OK;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import example.library.service.MemberExport;
import example.library.service.MemberSelector;
import example.library.service.MemberStore;
import jakarta.annotation.Nonnull;

/** Answers {@code GET /libraries/{id}/members}, with {@code ?late=true} for the members who are late. */
public class LibraryServer implements AutoCloseable {

    private static final Pattern MEMBERS = Pattern.compile("/libraries/([0-9a-f-]{36})/members");

    private static final int ANY_FREE_PORT = 0;
    private static final int DEFAULT_BACKLOG = 0;
    private static final int NO_DELAY = 0;

    private final HttpServer server;
    private final Set<UUID> libraryIds;
    private final MemberStore members;
    private final String token;

    /** Starts at a free port, for this computer only. */
    public LibraryServer(@Nonnull Set<UUID> libraryIds, @Nonnull MemberStore members, @Nonnull String token) {
        this.libraryIds = Set.copyOf(libraryIds);
        this.members = members;
        this.token = token;
        try {
            server = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), ANY_FREE_PORT), DEFAULT_BACKLOG);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.createContext("/", this::handle);
        server.start();
    }

    @Nonnull
    public URI uri() {
        return URI.create("http://localhost:" + server.getAddress().getPort());
    }

    @Override
    public void close() {
        server.stop(NO_DELAY);
    }

    private void handle(HttpExchange exchange) throws IOException {
        if (!("Bearer " + token).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            answer(exchange, ApiError.INVALID_TOKEN);
            return;
        }
        Matcher path = MEMBERS.matcher(exchange.getRequestURI().getPath());
        if (!path.matches()) {
            answer(exchange, ApiError.UNKNOWN_PATH);
            return;
        }
        UUID libraryId = UUID.fromString(path.group(1));
        if (!libraryIds.contains(libraryId)) {
            answer(exchange, ApiError.UNKNOWN_LIBRARY);
            return;
        }
        MemberSelector selector = new MemberSelector().libraryId(libraryId);
        String query = exchange.getRequestURI().getQuery();
        if ("late=true".equals(query)) {
            selector.withLoanDueBefore(LocalDate.now());
        } else if (query != null) {
            answer(exchange, ApiError.UNKNOWN_PARAMETER);
            return;
        }
        answer(exchange, HTTP_OK, new MemberExport().toJson(members.select(selector)));
    }

    private static void answer(HttpExchange exchange, ApiError error) throws IOException {
        answer(exchange, error.status(), "{\"error\":\"%s\"}".formatted(error.message()));
    }

    private static void answer(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
