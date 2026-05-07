package com.example.studylog.domain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class TopicTest {

    @Test
    public void idMustNotBeNull() {
        String name = "Java";
        Topic topic = new Topic(name);

        assertNotNull(topic.id());
    }

    @Test
    public void constructorRejectsNullName() {
        String invalidName = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Topic(invalidName));
        String expectedExceptionMessage = "value must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void overloadedConstructorRejectsNullId() {
        TopicId invalidId = null;
        TopicName name = new TopicName("Java");
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Topic(invalidId, name));
        String expectedExceptionMessage = "id must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void overloadedConstructorRejectsNullName() {
        TopicId id = new TopicId(UUID.randomUUID());
        TopicName invalidName = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Topic(id, invalidName));
        String expectedExceptionMessage = "name must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void existingTopicCanBeRecoveredViaOverloadedConstructor() {
        TopicId id = new TopicId(UUID.randomUUID());
        TopicName name = new TopicName("Java");
        Topic topic = new Topic(id, name);

        assertEquals(id, topic.id());
        assertEquals(name, topic.name());
    }

    @Test
    public void nameReturnsValueSetAtConstruction() {
        String name = "Java";
        Topic topic = new Topic(name);

        assertEquals(new TopicName(name), topic.name());
    }
}
