package example.library.conformance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.ClassNameFilter.STANDARD_INCLUDE_PATTERN;
import static org.junit.platform.engine.discovery.ClassNameFilter.includeClassNamePatterns;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

@Tag("conformance")
class AllCasesTest {

    @Test
    void everyCaseHasOneTestOrReasonWhyNot() throws IOException {
        List<String> accountedFor = new ArrayList<>(testedCases());
        accountedFor.addAll(casesIn("not-tested.txt"));

        assertThat(accountedFor).containsExactlyInAnyOrderElementsOf(casesIn("cases.txt"));
    }

    /** Lets JUnit look for the tests, so that a new class cannot be forgotten. It does not run them. */
    private static List<String> testedCases() {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("example.library"))
                .filters(includeClassNamePatterns(STANDARD_INCLUDE_PATTERN))
                .build();
        TestPlan plan = LauncherFactory.create().discover(request);

        return plan.getRoots().stream()
                .flatMap(root -> plan.getDescendants(root).stream())
                .filter(TestIdentifier::isTest)
                .map(test -> (MethodSource) test.getSource().orElseThrow())
                .map(source -> source.getJavaMethod().getAnnotation(Case.class))
                .filter(Objects::nonNull)
                .map(Case::value)
                .toList();
    }

    /** Every line is a number, a space, and the case or the reason. */
    private static List<String> casesIn(String fileName) throws IOException {
        try (InputStream file = AllCasesTest.class.getResourceAsStream("/conformance/" + fileName)) {
            List<String> lines = new String(file.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            assertThat(lines).allMatch(line -> line.matches("CASE-\\d+[a-z]? \\S.*"));
            return lines.stream().map(line -> line.split(" ")[0]).toList();
        }
    }
}
