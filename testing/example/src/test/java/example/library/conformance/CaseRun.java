package example.library.conformance;

import java.net.URI;
import java.util.List;

import io.restassured.RestAssured;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.RequestSpecification;

/**
 * Sends the requests of one case, and keeps them with their responses as evidence.
 * It writes a body of text, such as JSON. Form fields and files are not in the evidence.
 */
public class CaseRun implements Filter {

    /** The only headers that go into the evidence. A new header with a secret is then left out by itself. */
    private static final List<String> HEADERS = List.of("Accept", "Content-Type");

    private final URI server;
    private final StringBuilder traffic = new StringBuilder();

    CaseRun(URI server) {
        this.server = server;
    }

    public RequestSpecification given() {
        return givenToken(TestServer.TOKEN);
    }

    public RequestSpecification givenToken(String token) {
        return givenNoToken().header("Authorization", "Bearer " + token);
    }

    public RequestSpecification givenNoToken() {
        return RestAssured.given().baseUri(server.toString()).accept("application/json").filter(this);
    }

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification specification,
            FilterContext context) {
        // Written before the request is sent, so that it is also there when no response comes back.
        String path = request.getURI().substring(server.toString().length());
        traffic.append("## %s %s%n%n%s%n".formatted(request.getMethod(), path, allowed(request.getHeaders())));
        String body = request.getBody();
        if (body != null) {
            traffic.append(json(body));
        }
        try {
            Response response = context.next(request, specification);
            traffic.append("Response: %d%n%n%s%n%s".formatted(
                    response.statusCode(), allowed(response.headers()), json(response.asString())));
            return response;
        } catch (Exception e) {
            traffic.append("Response: none, %s%n%n".formatted(e.getClass().getSimpleName()));
            throw e;
        }
    }

    /** The requests and responses so far, as Markdown. */
    String traffic() {
        return traffic.toString();
    }

    private static String json(String body) {
        return "```json%n%s%n```%n%n".formatted(body);
    }

    private static String allowed(Headers headers) {
        StringBuilder lines = new StringBuilder();
        headers.asList().stream()
                .filter(header -> HEADERS.stream().anyMatch(header.getName()::equalsIgnoreCase))
                .forEach(header -> lines.append("    %s: %s%n".formatted(header.getName(), header.getValue())));
        return lines.toString();
    }
}
