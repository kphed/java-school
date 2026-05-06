package com.example.studylog.storage.dto;

import java.util.Objects;

public record TopicData(String id, String name) {
  public TopicData {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(name, "name must not be null");

    if (id.isBlank()) {
      throw new IllegalArgumentException("id must not be blank");
    }

    if (!isValidUUID(id)) {
      throw new IllegalArgumentException("id must not be invalid UUID");
    }

    if (name.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
  }

  public static boolean isValidUUID(String uuid) {
    try {
      java.util.UUID.fromString(uuid);

      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

}
