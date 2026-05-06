package com.example.studylog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

public class TopicNameTest {

    @Test
    public void valueRejectsIfNull() {
        String invalidValue = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TopicName(invalidValue));
        String expectedExceptionMessage = "value must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " ", "   ", "\t", "\n", "\r\n" })
    public void valueRejectsIfBlank(String invalidValue) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new TopicName(invalidValue));
        String expectedExceptionMessage = "value must not be blank";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "' Java ', Java",
            "'\tJava\n', Java",
            "'Cafe\u0301', Café",
            "'JAVA', JAVA",
            "'java\nspring', java spring"
    })
    public void valueReturnsValueSetAtConstruction(String unnormalizedValue, String normalizedValue) {
        TopicName topicName = new TopicName(unnormalizedValue);

        assertEquals(normalizedValue, topicName.value());
    }

    @ParameterizedTest
    @CsvSource({
            "' Java ', java",
            "'\tJava\n', java",
            "'Cafe\u0301', café",
            "'JAVA', java",
            "'java\nspring', java spring"
    })
    public void lookupKeyReturnsNormalizedLowercaseValue(String unnormalizedValue, String normalizedValue) {
        TopicName topicName = new TopicName(unnormalizedValue);

        assertEquals(normalizedValue, topicName.lookupKey());
    }
}
