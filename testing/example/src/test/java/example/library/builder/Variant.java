package example.library.builder;

import java.util.List;
import java.util.function.Supplier;

import jakarta.annotation.Nullable;

/** How much of an object a builder fills in. What the test has set always stays. */
public enum Variant {

    /** Only the required fields. */
    MINIMAL,

    /** Every field that can be filled together. */
    FULL;

    /** Null when the test has set nothing, except in a full object. */
    @Nullable
    public <T> T optional(@Nullable T fromTest, Supplier<T> example) {
        if (fromTest == null && this == FULL) {
            return example.get();
        }
        return fromTest;
    }

    /** Empty when the test has added nothing, except in a full object: that gets one example. */
    public <T> List<T> list(List<T> fromTest, Supplier<T> example) {
        if (fromTest.isEmpty() && this == FULL) {
            return List.of(example.get());
        }
        return List.copyOf(fromTest);
    }
}
