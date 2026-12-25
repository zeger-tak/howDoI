# Shared test base

## How do I test the same rules for many classes?
Several services add and find objects, and all follow the same rules. Write those rules in the [interface](example/src/main/java/example/library/service/Store.java), and one test per rule in an [abstract class](example/src/test/java/example/library/service/AbstractStoreTest.java):

```java
abstract class AbstractStoreTest<T, I> {

    protected abstract Store<T, I> emptyStore();

    /** Must give every object another id. */
    protected abstract TestDataBuilder<T> builder();

    /** An object with this id, and other data than {@code builder().minimal()}. */
    protected abstract T withId(I id);

    protected abstract I idOf(T object);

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
```

The [test of one service](example/src/test/java/example/library/service/BookStoreTest.java) only fills in those four methods. It gets every test, also the ones that you add later.

## Which rules are worth testing this way?
The ones that are easy to forget in a new service:

- An added object is found with all its data, with only the required fields and with every field.
- Each id gives its own object. A test with one object does not notice a service that always returns the first.
- An unknown id is not found, also when the service does contain something.
- An id that already exists is refused, and the first object stays as it is. Add a second object with **other data**: with the same object twice, you do not see that it was overwritten.
- The same id twice in one list is refused too.
- When one object of a list is refused, none is added. Put the refused one **last**: if it comes first, a service that stops halfway passes as well.

The first rule is worth most with a real database, where a forgotten column loses data. The stores in the example keep the object in memory, so they return the very same one.

When a service can also change and delete, which the example cannot:

- An update from the minimal to the full object is read back completely. A field that only the update forgets is easy to miss.
- An update of one field leaves the others as they are.
- Deleting removes only that object, and an unknown id gives the result that the interface promises.

## What can go wrong?
- **A service without a test class.** Nobody notices that the shared tests do not run for it. Look for this in the code review, or check it with [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html).
- **A service that differs.** Do not add a method such as `supportsLists()` that skips tests. Either the service breaks the rule, or the rule does not belong in the shared interface.
- **Everything ends up in the base class.** Keep only the shared rules there. Database setup, logins and helpers go in classes of their own, because a test can extend only one class.
- **The failure is hard to find.** The stack trace points to the abstract class. Look at the class name in front of it: `BookStoreTest>AbstractStoreTest.nothingIsAddedWhenOneIsRefused`.

## When do I not use one?
With one or two classes, or when they only look alike. Two tests that repeat some lines are easier to read than a base class with type parameters.

JUnit can also put the tests in an [interface with default methods](https://docs.junit.org/6.1.3/writing-tests/test-interfaces-and-default-methods.html). A test class can then follow the rules of more than one interface.

A [mapper round trip](Mapper-round-trips.md) is another use of the same idea.
