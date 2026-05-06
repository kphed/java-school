package com.example.studylog.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

class JsonStorageHelper {
  private final ObjectMapper objectMapper;

  JsonStorageHelper(ObjectMapper objectMapper) {
    Objects.requireNonNull(objectMapper, "objectMapper must not be null");

    this.objectMapper = objectMapper;
  }

  void createDirectory(Path path, String exceptionMessage) {
    Objects.requireNonNull(path, "path must not be null");
    Objects.requireNonNull(exceptionMessage, "exceptionMessage must not be null");

    try {
      Files.createDirectories(path);
    } catch (IOException e) {
      throw new StorageException(exceptionMessage, e);
    }
  }

  <T> T readJsonFile(Path path, TypeReference<T> type, T defaultValue, String exceptionMessage) {
    Objects.requireNonNull(path, "path must not be null");
    Objects.requireNonNull(type, "type must not be null");
    Objects.requireNonNull(defaultValue, "defaultValue must not be null");
    Objects.requireNonNull(exceptionMessage, "exceptionMessage must not be null");

    if (!Files.exists(path)) {
      return defaultValue;
    }

    try {
      return objectMapper.readValue(path.toFile(), type);
    } catch (JacksonException e) {
      throw new StorageException(exceptionMessage, e);
    }
  }

  <T> void writeJsonFile(Path path, T data, String exceptionMessage) {
    Objects.requireNonNull(path, "path must not be null");
    Objects.requireNonNull(data, "data must not be null");
    Objects.requireNonNull(exceptionMessage, "exceptionMessage must not be null");

    try {
      objectMapper.writerWithDefaultPrettyPrinter().writeValue(path, data);
    } catch (JacksonException e) {
      throw new StorageException(exceptionMessage, e);
    }
  }
}
