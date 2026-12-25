package example.library.conformance;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** A test for one case of the specification. It can have a {@link CaseRun} as parameter, and leaves an evidence file. */
@Test
@Tag("conformance")
@ExtendWith(CaseExtension.class)
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Case {

    /** The number in the specification, see {@code conformance/cases.txt}. */
    String value();

    /** What the specification says about the result. */
    String expected();
}
