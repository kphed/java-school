package com.example.studylog.domain;

import java.util.Objects;
import java.util.Set;

public class StudySession {

    private final Topic topic;
    private final int minutes;
    private final String notes;
    private final Set<Tag> tags;
    private SessionStatus status;

    public StudySession(Topic topic, int minutes, String notes, Set<Tag> tags) {
        Objects.requireNonNull(topic, "topic must not be null");
        Objects.requireNonNull(notes, "notes must not be null");
        Objects.requireNonNull(tags, "tags must not be null");

        if (minutes <= 0) {
            throw new IllegalArgumentException("minutes must be greater than 0");
        }

        this.topic = topic;
        this.minutes = minutes;
        this.notes = notes;
        this.tags = Set.copyOf(tags);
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

    public Set<Tag> tags() {
        return this.tags;
    }

    public SessionStatus status() {
        return this.status;
    }

    public void markStarted() {
        if (this.status != SessionStatus.PLANNED) {
            throw new IllegalStateException("status must be planned");
        }

        this.status = SessionStatus.STARTED;
    }

    public void markCompleted() {
        if (this.status != SessionStatus.STARTED) {
            throw new IllegalStateException("status must be started");
        }

        this.status = SessionStatus.COMPLETED;
    }
}
