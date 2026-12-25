package example.library.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Compares JSON with a file in {@code src/test/resources/reference}. */
public final class JsonReference {

    static final Path OUTPUT = Path.of("target", "reference");

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private JsonReference() {
    }

    /**
     * Leaves the actual JSON in {@code target/reference}, to compare the files or to make a new reference.
     *
     * @param tokens the value of each token in the reference, such as {@code {YESTERDAY}}
     */
    public static void assertMatchesReference(String name, String actual, Map<String, String> tokens) {
        Path output = write(name, actual);
        String reference = read(name);
        if (reference == null) {
            fail("No reference/%s. Check every value in %s before you copy it there.", name, output);
        }
        for (Map.Entry<String, String> token : tokens.entrySet()) {
            reference = reference.replace(token.getKey(), token.getValue());
        }
        assertThat(differences(valuesByPath(reference), valuesByPath(actual)))
                .as("Differences between reference/%s and %s", name, output)
                .isEmpty();
    }

    private static List<String> differences(Map<String, String> reference, Map<String, String> actual) {
        Set<String> paths = new TreeSet<>(reference.keySet());
        paths.addAll(actual.keySet());
        return paths.stream()
                .filter(path -> !Objects.equals(reference.get(path), actual.get(path)))
                .map(path -> "%s: reference has %s, actual has %s".formatted(path,
                        reference.getOrDefault(path, "nothing"), actual.getOrDefault(path, "nothing")))
                .toList();
    }

    /**
     * One entry per value, such as {@code /0/loans/1/dueOn} with {@code null}. An unusual name gets quotes, so that
     * {@code {"a/b": 1}} and {@code {"0": 1}} differ from {@code {"a": {"b": 1}}} and {@code [1]}.
     */
    private static Map<String, String> valuesByPath(String json) {
        Map<String, String> values = new TreeMap<>();
        collect("", JSON.readTree(json), values);
        return values;
    }

    private static void collect(String path, JsonNode node, Map<String, String> values) {
        if (node.isEmpty()) {
            values.put(path, node.toString());
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                collect(path + "/" + i, node.get(i), values);
            }
        } else {
            node.properties().forEach(field -> collect(path + "/" + nameInPath(field.getKey()), field.getValue(), values));
        }
    }

    private static String nameInPath(String name) {
        return name.matches("[A-Za-z_][A-Za-z0-9_-]*") ? name : JSON.writeValueAsString(name);
    }

    private static Path write(String name, String actual) {
        try {
            Files.createDirectories(OUTPUT);
            return Files.writeString(OUTPUT.resolve(name), actual);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String read(String name) {
        try (InputStream file = JsonReference.class.getResourceAsStream("/reference/" + name)) {
            return file == null ? null : new String(file.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
