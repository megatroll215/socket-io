package com.mobi.demo.annotations;

import org.springframework.messaging.handler.annotation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface UpperCase {
    String message() default "must be uppercase";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * true: null được coi là hợp lệ (dùng @NotBlank/@NotNull nếu muốn bắt buộc)
     */
    boolean allowNull() default true;

    /**
     * true: trim trước khi validate (ví dụ " ABC " -> "ABC")
     */
    boolean trim() default true;
}
