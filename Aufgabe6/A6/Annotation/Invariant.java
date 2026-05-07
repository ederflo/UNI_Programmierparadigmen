package A6.Annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@getMemberName(name = "David Hofauer")
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Invariant {
    String condition();
}
