package com.example.studylog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

public class TagTest {

    @Test
    public void valueThrowsIfNull() {
        String invalidValue = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Tag(invalidValue));
        String expectedExceptionMessage = "value must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " ", "   ", "\t", "\n", "\r\n" })
    public void valueThrowsIfBlank(String invalidValue) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Tag(invalidValue));
        String expectedExceptionMessage = "value must not be blank";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "' Java ', java",
            "'\tJava\n', java",
            "'Cafe\u0301', café",
            "'JAVA', java",
            "'java\nspring', java spring"
    })
    public void valueReturnsNormalizedValueSetAtConstruction(String unnormalizedValue, String normalizedValue) {
        Tag tag = new Tag(unnormalizedValue);

        assertEquals(normalizedValue, tag.value());
    }

    @Test
    public void valuesAreEqualDueToNormalization() {
        assertEquals(new Tag("Java"), new Tag("java"));
    }
}
