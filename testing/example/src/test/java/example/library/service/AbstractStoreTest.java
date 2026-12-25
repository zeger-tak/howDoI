package example.library.service;

import static example.library.helper.DataAssert.assertSameData;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import example.library.builder.TestDataBuilder;
import example.library.builder.Variant;

/** One test per rule of {@link Store}. A subclass only says which store, and how to make an object for it. */
abstract class AbstractStoreTest<T, I> {

    protected abstract Store<T, I> emptyStore();

    /** Must give every object another id. */
    protected abstract TestDataBuilder<T> builder();

    /** An object with this id, and other data than {@code builder().minimal()}. */
    protected abstract T withId(I id);

    protected abstract I idOf(T object);

    @ParameterizedTest
    @EnumSource
    void addedObjectIsFoundWithAllItsData(Variant variant) {
        Store<T, I> store = emptyStore();
        T object = builder().build(variant);

        store.add(object);

        assertSameData(object, store.find(idOf(object)));
        assertSameData(object, store.get(idOf(object)));
    }

    @Test
    void eachIdGivesItsOwnObject() {
        Store<T, I> store = emptyStore();
        T first = builder().minimal();
        T second = builder().minimal();

        store.addAll(List.of(first, second));

        assertSameData(first, store.get(idOf(first)));
        assertSameData(second, store.get(idOf(second)));
    }

    @Test
    void unknownIdIsNotFound() {
        Store<T, I> store = emptyStore();
        store.add(builder().minimal());
        I unknown = idOf(builder().minimal());

        assertThat(store.find(unknown)).isNull();
        assertThatThrownBy(() -> store.get(unknown)).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void sameIdIsRefused() {
        Store<T, I> store = emptyStore();
        T first = builder().minimal();
        T second = withId(idOf(first));
        store.add(first);

        assertThatThrownBy(() -> store.add(second)).isInstanceOf(IllegalStateException.class);
        assertSameData(first, store.get(idOf(first)));
    }

    @Test
    void sameIdTwiceInOneListIsRefused() {
        Store<T, I> store = emptyStore();
        T first = builder().minimal();
        T second = withId(idOf(first));

        assertThatThrownBy(() -> store.addAll(List.of(first, second))).isInstanceOf(IllegalStateException.class);
        assertThat(store.find(idOf(first))).isNull();
    }

    @Test
    void nothingIsAddedWhenOneIsRefused() {
        Store<T, I> store = emptyStore();
        T existing = builder().minimal();
        T added = builder().minimal();
        store.add(existing);

        assertThatThrownBy(() -> store.addAll(List.of(added, existing))).isInstanceOf(IllegalStateException.class);
        assertThat(store.find(idOf(added))).isNull();
    }
}
