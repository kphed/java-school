package com.example.studylog.config.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
import java.lang.annotation.Target;

import jakarta.inject.Qualifier;

@Qualifier
@Target({ ElementType.METHOD, ElementType.PARAMETER })
@Retention(RUNTIME)
public @interface StderrPrintWriter {

}
