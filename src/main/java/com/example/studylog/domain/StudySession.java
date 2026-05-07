package com.example.studylog.domain;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class StudySession {

    private final StudySessionId id;
    private final Topic topic;
    private final int minutes;
    private final String notes;
    private final Set<Tag> tags;
    private SessionStatus status;

    public StudySession(Topic topic, int minutes, String notes, Set<Tag> tags) {
        this(new StudySessionId(UUID.randomUUID()), SessionStatus.PLANNED, topic, minutes, notes, tags);
    }

    public StudySession(StudySessionId id, SessionStatus status, Topic topic, int minutes, String notes,
            Set<Tag> tags) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(topic, "topic must not be null");
        Objects.requireNonNull(notes, "notes must not be null");
        Objects.requireNonNull(tags, "tags must not be null");

        if (minutes <= 0) {
            throw new IllegalArgumentException("minutes must be greater than 0");
        }

        if (tags.isEmpty()) {
            throw new IllegalArgumentException("tags must not be empty");
        }

        this.id = id;
        this.status = status;
        this.topic = topic;
        this.minutes = minutes;
        this.notes = notes;
        this.tags = Set.copyOf(tags);
    }

    public StudySessionId id() {
        return this.id;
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
