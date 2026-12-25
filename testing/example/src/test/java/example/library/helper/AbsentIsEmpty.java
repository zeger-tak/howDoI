package example.library.helper;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.assertj.core.api.recursive.comparison.DefaultRecursiveComparisonIntrospectionStrategy;

/**
 * Shows the recursive comparison an empty value where a field of one of these types is null.
 * Does not look at inherited fields.
 */
class AbsentIsEmpty extends DefaultRecursiveComparisonIntrospectionStrategy {

    private static final Map<Class<?>, Object> EMPTY_VALUES = Map.of(
            List.class, List.of(),
            Set.class, Set.of(),
            Map.class, Map.of(),
            String[].class, new String[0]);

    @Override
    public Object getChildNodeValue(String name, Object parent) {
        Object value = super.getChildNodeValue(name, parent);
        return value == null ? EMPTY_VALUES.get(typeOf(name, parent)) : value;
    }

    private static Class<?> typeOf(String name, Object parent) {
        try {
            return parent.getClass().getDeclaredField(name).getType();
        } catch (NoSuchFieldException e) {
            return Object.class;
        }
    }
}
