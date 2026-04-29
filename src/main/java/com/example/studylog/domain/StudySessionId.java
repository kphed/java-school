package com.example.studylog.domain;

import java.util.Objects;
import java.util.UUID;

public record StudySessionId(UUID value) {

    public StudySessionId {
        Objects.requireNonNull(value, "value must not be null");
    }
}
