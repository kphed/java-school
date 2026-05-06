package com.example.studylog.domain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

public class TopicTest {

    @Test
    public void idMustNotBeNull() {
        String name = "Java";
        Topic topic = new Topic(name);

        assertNotNull(topic.id());
    }

    @Test
    public void idCanBeSetInOverloadedConstructor() {
        TopicId id = new TopicId(UUID.randomUUID());
        String name = "Java";
        Topic topic = new Topic(id, name);

        assertEquals(id, topic.id());
    }

    @Test
    public void nameReturnsValueSetAtConstruction() {
        String name = "Java";
        Topic topic = new Topic(name);

        assertEquals(new TopicName(name), topic.name());
    }
}
