package com.example.studylog.storage.dto;

import java.util.Objects;
import java.util.Set;

import com.example.studylog.domain.SessionStatus;
import com.example.studylog.domain.TopicName;

public record StudySessionData(String id, SessionStatus status, TopicName topicName, int minutes, String notes,
    Set<String> tags) {
  public StudySessionData {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(status, "status must not be null");
    Objects.requireNonNull(topicName, "topicName must not be null");
    Objects.requireNonNull(notes, "notes must not be null");
    Objects.requireNonNull(tags, "tags must not be null");

    if (!DataHelper.isValidUUID(id)) {
      throw new IllegalArgumentException("id must not be invalid UUID");
    }
  }
}
