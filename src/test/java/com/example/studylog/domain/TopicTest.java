package com.example.studylog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class TopicTest {

    @Test
    public void idMustNotBeNull() {
        String name = "Java";
        Topic topic = new Topic(name);
        TopicId id = topic.id();

        assertNotNull(id);
    }

    @Test
    public void nameMustNotBeNull() {
        String invalidName = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Topic(invalidName)
        );
        String expectedExceptionMessage = "name must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t", "\n", "\r\n"})
    public void nameMustNotBeEmptyOrBlank(String invalidName) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Topic(invalidName)
        );
        String expectedExceptionMessage = "name must not be empty or blank";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void nameReturnsValueSetAtConstruction() {
        String name = "Java";
        Topic topic = new Topic(name);

        assertEquals(name, topic.name());
    }
}
