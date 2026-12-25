package example.library.builder;

public abstract class TestDataBuilder<T> {

    public T minimal() {
        return build(Variant.MINIMAL);
    }

    public T full() {
        return build(Variant.FULL);
    }

    public abstract T build(Variant variant);
}
