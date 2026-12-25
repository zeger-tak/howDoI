package example.library.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration.CollectionAssertionPolicy.COLLECTION_OBJECT_AND_ELEMENTS;
import static org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration.MapAssertionPolicy.MAP_OBJECT_AND_ENTRIES;

import java.lang.reflect.Array;
import java.lang.reflect.RecordComponent;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Nullable;

/** The names in {@code except} are paths from the object that is checked, such as {@code id.cardNumber}. */
public final class DataAssert {

    private DataAssert() {
    }

    /** Compares field by field. A list, set, map or string array that is null equals an empty one. */
    public static void assertSameData(Object expected, Object actual, String... except) {
        assertThat(actual)
                .usingRecursiveComparison()
                .withIntrospectionStrategy(new AbsentIsEmpty())
                .ignoringFields(except)
                .isEqualTo(expected);
    }

    /** Fails on a null or an empty list, set, map or array, at any depth. */
    public static void assertEveryFieldIsFilled(Object actual, String... except) {
        assertThat(actual)
                .usingRecursiveAssertion()
                .withCollectionAssertionPolicy(COLLECTION_OBJECT_AND_ELEMENTS)
                .withMapAssertionPolicy(MAP_OBJECT_AND_ENTRIES)
                .ignoringFields(except)
                .allFieldsSatisfy(value -> !isEmpty(value));
    }

    /**
     * Fails on a required component that is null, on a {@link Nullable} component with a value,
     * and on a list, set or map that is not empty. It does not look inside a list, set or map in {@code except}.
     */
    public static void assertOnlyRequiredFieldsAreFilled(Record actual, String... except) {
        assertOnlyRequiredFieldsAreFilled("", actual, List.of(except));
    }

    private static void assertOnlyRequiredFieldsAreFilled(String parentPath, Record actual, List<String> except) {
        for (RecordComponent component : actual.getClass().getRecordComponents()) {
            String path = parentPath + component.getName();
            if (except.contains(path)) {
                continue;
            }
            Object value = valueOf(component, actual);
            boolean optional = component.isAnnotationPresent(Nullable.class)
                    || value instanceof Collection<?> || value instanceof Map<?, ?>;
            if (optional) {
                assertThat(isEmpty(value)).as("%s is not required, so it must be empty in a minimal object. It has value %s", path, value).isTrue();
            } else {
                assertThat(value).as("%s is required", path).isNotNull();
                if (value instanceof Record nested) {
                    assertOnlyRequiredFieldsAreFilled(path + ".", nested, except);
                }
            }
        }
    }

    private static boolean isEmpty(@Nullable Object value) {
        return value == null
                || value instanceof Collection<?> collection && collection.isEmpty()
                || value instanceof Map<?, ?> map && map.isEmpty()
                || value.getClass().isArray() && Array.getLength(value) == 0;
    }

    private static Object valueOf(RecordComponent component, Record instance) {
        try {
            return component.getAccessor().invoke(instance);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + component, e);
        }
    }
}
