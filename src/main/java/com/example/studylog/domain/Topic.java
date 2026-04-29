package com.example.studylog.domain;

import java.util.Objects;
import java.util.UUID;

public class Topic {

    private final TopicId id;
    private final String name;

    public Topic(String name) {
        Objects.requireNonNull(name, "name must not be null");

        if (name.isEmpty() || name.isBlank()) {
            throw new IllegalArgumentException("name must not be empty or blank");
        }

        this.id = new TopicId(UUID.randomUUID());
        this.name = name;
    }

    public TopicId id() {
        return this.id;
    }

    public String name() {
        return this.name;
    }
}
