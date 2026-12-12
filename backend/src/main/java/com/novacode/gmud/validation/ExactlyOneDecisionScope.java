package com.novacode.gmud.validation;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Documented
@Target(TYPE)
@Retention(RUNTIME)
@Constraint(validatedBy = ExactlyOneDecisionScopeValidator.class)
public @interface ExactlyOneDecisionScope {
    String message() default "{decisaoExecutiva.escopoExclusivo}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
