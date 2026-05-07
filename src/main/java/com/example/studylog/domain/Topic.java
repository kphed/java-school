package com.example.studylog.domain;

import java.util.Objects;
import java.util.UUID;

public class Topic {

    private final TopicId id;
    private final TopicName name;

    public Topic(String name) {
        this.id = new TopicId(UUID.randomUUID());
        this.name = new TopicName(name);
    }

    public Topic(TopicId id, TopicName name) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");

        this.id = id;
        this.name = name;
    }

    public TopicId id() {
        return this.id;
    }

    public TopicName name() {
        return this.name;
    }
}
