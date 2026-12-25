package example.library.conformance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.ConnectException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.opentest4j.TestAbortedException;

import example.library.conformance.CaseExtension.StartedServer;
import example.library.data.Wonderland;
import example.library.http.LibraryServer;

@Tag("conformance")
class EvidenceTest {

    @Test
    void hasRequestAndResponseButNoToken() {
        try (LibraryServer server = TestServer.start()) {
            CaseRun run = new CaseRun(server.uri());

            run.given().get("/libraries/{id}/members", Wonderland.LIBRARY.id());

            assertThat(run.traffic())
                    .contains("GET /libraries/" + Wonderland.LIBRARY.id() + "/members", "Response: 200", "White Rabbit")
                    .containsIgnoringCase("Content-Type: application/json")
                    .doesNotContain(TestServer.TOKEN, "Authorization");
        }
    }

    @Test
    void hasBodyOfRequest() {
        try (LibraryServer server = TestServer.start()) {
            CaseRun run = new CaseRun(server.uri());

            run.given().contentType("application/json").body("{\"name\":\"Dinah\"}").post("/cats");

            assertThat(run.traffic()).contains("POST /cats", "{\"name\":\"Dinah\"}", "Response: 404");
        }
    }

    @Test
    void hasRequestThatGotNoResponse() {
        LibraryServer server = TestServer.start();
        CaseRun run = new CaseRun(server.uri());
        server.close();

        assertThatThrownBy(() -> run.given().get("/cats")).isInstanceOf(ConnectException.class);
        assertThat(run.traffic()).contains("GET /cats", "Response: none, ConnectException");
    }

    @Test
    void failedStartIsKeptForEveryCase() {
        Error failure = new ExceptionInInitializerError("mistake in the fixed data");

        StartedServer started = StartedServer.start(() -> {
            throw failure;
        });

        assertThat(started.failure()).isSameAs(failure);
    }

    @Test
    void saysWhetherCasePassedAndWhyNot() {
        assertThat(reportOf(null)).contains("Result: passed");
        assertThat(reportOf(new AssertionError("late", new IllegalStateException("no clock"))))
                .contains("Result: FAILED", "    java.lang.AssertionError: late", "    java.lang.IllegalStateException: no clock");
        assertThat(reportOf(new TestAbortedException("no server"))).contains("Result: not run", "no server");
    }

    private static String reportOf(Throwable failure) {
        return CaseExtension.report("CASE-000", "Status 200", "", failure);
    }
}
