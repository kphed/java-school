package com.example.studylog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

public class TopicTest {

    @Test
    public void idMustNotBeNull() {
        String name = "Java";
        Topic topic = new Topic(name);
        TopicId id = topic.id();

        assertNotNull(id);
    }

    @Test
    public void nameReturnsValueSetAtConstruction() {
        String name = "Java";
        Topic topic = new Topic(name);

        assertEquals(new TopicName(name), topic.name());
    }
}
