# Java testing

## How do I run one test in several variants?

Use `@TestTemplate` with a [`TestTemplateInvocationContextProvider`](https://docs.junit.org/current/writing-tests/test-templates.html), which returns one context per variant. All variants run in the same JVM, so expensive setup such as containers can be shared.

```java
@TestTemplate
@ExtendWith(VariantProvider.class)
void works() { ... }
```

Often this is wrapped in an own annotation, for example `@VariantTest`. Do not add `@Test` to the same method: JUnit then registers it twice, as a test and as a template, and reports a possible configuration error. With an own annotation the double registration is easy to miss.

## Why does my rollback test not see a rollback?
The test opened a transaction itself, for example with `@Transactional` on the test method. The code under test joins that
transaction, so nothing is rolled back yet when the assertions read the data.

Let the code under test own its transaction, and put no `@Transactional` on the test:

```java
Order order = new OrderBuilder().minimal();
doThrow(new IllegalStateException()).when(invoices).create(order); // the step after the order is stored

assertThatThrownBy(() -> checkout.place(order)).isInstanceOf(IllegalStateException.class);
assertThat(orders.find(order.id())).isNull();
```

Replace only the step that must fail (in Quarkus with `@InjectSpy`). If `orders` is a mock as well, nothing is stored at all, and the test passes without a rollback. For the same reason, let the failing step come after the first write.

_The snippet was not run as written._

## Why does my ArchUnit rule miss subclasses of an annotated class?
`JavaClass.isAnnotatedWith` in [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) only sees annotations on the
class itself. If the annotation is marked `@Inherited`, Java reflection also finds it on subclasses, so the rule can disagree
with the code that reads the annotation at runtime. Ask the reflected class instead (it must be on the test classpath):

```java
boolean marked = javaClass.reflect().isAnnotationPresent(Secured.class);
```
