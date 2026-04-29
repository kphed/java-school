package com.example.studylog.domain;

import java.util.Objects;
import java.util.UUID;

public record TopicId(UUID value) {

    public TopicId {
        Objects.requireNonNull(value, "value must not be null");
    }
}
