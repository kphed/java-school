package com.example.studylog.storage;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.ObjectMapper;

public class JsonStudyLogRepositoryTest {
  private static record JsonStudyLogRepositoryFixture(
      Path topicsFilePath,
      Path sessionsFilePath,
      JsonStorageHelper storageHelper,
      JsonStudyLogRepository logRepository) {
  };

  @TempDir
  Path tempDir;

  @Test
  public void constructorRejectsNullTopicsFilePath() {
    Path invalidTopicsFilePath = null;
    Path sessionsFilePath = getSessionsFilePath();
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(invalidTopicsFilePath, sessionsFilePath, storageHelper));
    String expectedExceptionMessage = "topicsFilePath must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorRejectsNullSessionsFilePath() {
    Path topicsFilePath = getTopicsFilePath();
    Path invalidSessionsFilePath = null;
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(topicsFilePath, invalidSessionsFilePath, storageHelper));
    String expectedExceptionMessage = "sessionsFilePath must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorRejectsNullStorageHelper() {
    Path topicsFilePath = getTopicsFilePath();
    Path sessionsFilePath = getSessionsFilePath();
    JsonStorageHelper invalidStorageHelper = null;
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(topicsFilePath, sessionsFilePath, invalidStorageHelper));
    String expectedExceptionMessage = "storageHelper must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorCreatesTopicsDirectory() {
    assertFalse(Files.isDirectory(getTopicsFilePath().getParent()));

    JsonStudyLogRepositoryFixture fixture = newLogRepository();
    Path topicsDirectory = fixture.topicsFilePath().getParent();

    assertTrue(Files.isDirectory(topicsDirectory));
  }

  @Test
  public void constructorCreatesSessionsDirectory() {
    assertFalse(Files.isDirectory(getSessionsFilePath().getParent()));

    JsonStudyLogRepositoryFixture fixture = newLogRepository();
    Path sessionsDirectory = fixture.sessionsFilePath().getParent();

    assertTrue(Files.isDirectory(sessionsDirectory));
  }

  private JsonStudyLogRepositoryFixture newLogRepository() {
    Path topicsFilePath = getTopicsFilePath();
    Path sessionsFilePath = getSessionsFilePath();
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());

    return new JsonStudyLogRepositoryFixture(topicsFilePath, sessionsFilePath, storageHelper,
        new JsonStudyLogRepository(topicsFilePath, sessionsFilePath, storageHelper));
  }

  private Path getTopicsFilePath() {
    return tempDir.resolve("logs").resolve("topics.json");
  }

  private Path getSessionsFilePath() {
    return tempDir.resolve("logs").resolve("sessions.json");
  }
}
