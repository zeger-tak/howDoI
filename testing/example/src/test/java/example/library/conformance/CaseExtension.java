package example.library.conformance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.opentest4j.TestAbortedException;

import example.library.http.LibraryServer;
import jakarta.annotation.Nullable;

/** Gives every case the same server, and writes its evidence when it is finished. */
class CaseExtension implements ParameterResolver, AfterEachCallback {

    private static final Namespace NAMESPACE = Namespace.create(CaseExtension.class);
    /** A folder per run, so that files of an earlier run do not get mixed with these. */
    private static final Path EVIDENCE = Path.of("target", "evidence",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH-mm-ss")));

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == CaseRun.class;
    }

    @Override
    public CaseRun resolveParameter(ParameterContext parameter, ExtensionContext context) {
        CaseRun run = new CaseRun(server(context).uri());
        context.getStore(NAMESPACE).put(CaseRun.class, run);
        return run;
    }

    @Override
    public void afterEach(ExtensionContext context) throws IOException {
        Case testCase = context.getRequiredTestMethod().getAnnotation(Case.class);
        // There is no run when the server did not start. The case then still gets a file, which says that it failed.
        CaseRun run = context.getStore(NAMESPACE).get(CaseRun.class, CaseRun.class);
        Files.createDirectories(EVIDENCE);
        Files.writeString(EVIDENCE.resolve(testCase.value() + ".md"), report(testCase.value(), testCase.expected(),
                run == null ? "No request was sent." : run.traffic(), context.getExecutionException().orElse(null)));
    }

    /** @param failure null when the case has passed */
    static String report(String id, String expected, String traffic, @Nullable Throwable failure) {
        return "# %s%n%nExpected: %s%n%nResult: %s%n%n%s".formatted(id, expected,
                result(failure), traffic);
    }

    private static String result(@Nullable Throwable failure) {
        if (failure == null) {
            return "passed";
        }
        StringBuilder reason = new StringBuilder();
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            reason.append(cause).append(System.lineSeparator());
        }
        return "%s%n%n%s".formatted(failure instanceof TestAbortedException ? "not run" : "FAILED",
                reason.toString().strip().indent(4).stripTrailing());
    }

    /** The root store is shared by all test classes, and closes the server after the last test. */
    private static LibraryServer server(ExtensionContext context) {
        StartedServer started = context.getRoot().getStore(NAMESPACE)
                .computeIfAbsent(StartedServer.class, key -> StartedServer.start(TestServer::start), StartedServer.class);
        if (started.failure() != null) {
            throw new IllegalStateException("The test server did not start", started.failure());
        }
        return started.server();
    }

    /** Also remembers a failure. The store does not: it would start the server again for every case. */
    record StartedServer(@Nullable LibraryServer server, @Nullable Throwable failure)
            implements AutoCloseable {

        static StartedServer start(Supplier<LibraryServer> server) {
            try {
                return new StartedServer(server.get(), null);
            } catch (RuntimeException | Error e) {
                return new StartedServer(null, e);
            }
        }

        @Override
        public void close() {
            if (server != null) {
                server.close();
            }
        }
    }
}
