package com.example.studylog.domain;

import java.util.Objects;

public class StudySession {

    private final Topic topic;
    private final int minutes;
    private final String notes;
    private SessionStatus status;

    public StudySession(Topic topic, int minutes, String notes) {
        Objects.requireNonNull(topic, "topic must not be null");
        Objects.requireNonNull(notes, "notes must not be null");

        if (minutes <= 0) {
            throw new IllegalArgumentException("minutes must be greater than 0");
        }

        this.topic = topic;
        this.minutes = minutes;
        this.notes = notes;
        this.status = SessionStatus.PLANNED;
    }

    public Topic topic() {
        return this.topic;
    }

    public int minutes() {
        return this.minutes;
    }

    public String notes() {
        return this.notes;
    }

    public SessionStatus status() {
        return this.status;
    }
}
