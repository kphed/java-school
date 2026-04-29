package com.example.studylog.domain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class TopicIdTest {

    @Test
    public void valueThrowsIfNull() {
        UUID invalidValue = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TopicId(invalidValue)
        );
        String expectedExceptionMessage = "value must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void valueReturnsValueSetAtConstruction() {
        UUID value = UUID.randomUUID();
        TopicId topicId = new TopicId(value);

        assertEquals(value, topicId.value());
    }

}
