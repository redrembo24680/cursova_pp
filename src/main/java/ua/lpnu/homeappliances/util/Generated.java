package ua.lpnu.homeappliances.util;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Custom annotation to mark code as generated or excluded from coverage analysis.
 * JaCoCo automatically filters out classes/methods annotated with any annotation
 * whose simple name is "Generated".
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
public @interface Generated {
}
