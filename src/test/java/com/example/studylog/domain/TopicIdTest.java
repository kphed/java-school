package com.example.studylog.domain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class TopicIdTest {

    @Test
    public void valueIsNotNull() {
        TopicId topicId = new TopicId(UUID.randomUUID());

        assertNotEquals(topicId, null);
    }

    @Test
    public void valueThrowsIfNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TopicId(null)
        );

        assertEquals("value must not be null", exception.getMessage());
    }
}
