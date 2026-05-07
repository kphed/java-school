package com.example.studylog.storage;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.ObjectMapper;

public class JsonStudyLogRepositoryTest {
  @TempDir
  Path tempDir;

  @Test
  public void constructorRejectsNullTopicsFilePath() {
    Path invalidTopicsFilePath = null;
    Path sessionsFilePath = tempDir.resolve("logs").resolve("sessions");
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(invalidTopicsFilePath, sessionsFilePath, storageHelper));
    String expectedExceptionMessage = "topicsFilePath must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorRejectsNullSessionsFilePath() {
    Path topicsFilePath = tempDir.resolve("logs").resolve("topics");
    Path invalidSessionsFilePath = null;
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(topicsFilePath, invalidSessionsFilePath, storageHelper));
    String expectedExceptionMessage = "sessionsFilePath must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorRejectsNullStorageHelper() {
    Path topicsFilePath = tempDir.resolve("logs").resolve("topics");
    Path sessionsFilePath = tempDir.resolve("logs").resolve("sessions");
    JsonStorageHelper invalidStorageHelper = null;
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(topicsFilePath, sessionsFilePath, invalidStorageHelper));
    String expectedExceptionMessage = "storageHelper must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }
}
