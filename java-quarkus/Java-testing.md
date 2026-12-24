# Java testing

## How do I run one test in several variants?

Use `@TestTemplate` with a [`TestTemplateInvocationContextProvider`](https://docs.junit.org/current/writing-tests/test-templates.html), which returns one context per variant. All variants run in the same JVM, so expensive setup such as containers can be shared.

```java
@TestTemplate
@ExtendWith(VariantProvider.class)
void works() { ... }
```

Often this is wrapped in an own annotation, for example `@VariantTest`. Do not add `@Test` to the same method: JUnit then registers it twice, as a test and as a template, and reports a possible configuration error. With an own annotation the double registration is easy to miss.
