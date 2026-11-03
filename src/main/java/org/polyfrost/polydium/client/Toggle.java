package org.polyfrost.polydium.client;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a static boolean field of {@link PolydiumToggles} as a user-facing setting.
 * Settings are persisted by {@code PolydiumConfig} and shown in the Cloth Config screen.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Toggle {
    String title();

    String description() default "";
}
