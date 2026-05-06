package com.example.studylog.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.ObjectMapper;

public class JsonStorageHelperTest {
  private static final JsonStorageHelper STORAGE_HELPER = new JsonStorageHelper(new ObjectMapper());

  @TempDir
  Path tempDir;

  @Test
  public void createDirectoryRejectsIfPathIsNull() {
    Path invalidPath = null;
    String exceptionMessage = "exception";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.createDirectory(invalidPath, exceptionMessage));
    String expectedExceptionMessage = "path must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void createDirectoryRejectsIfExceptionMessageIsNull() {
    Path path = tempDir.resolve("logs");
    String invalidExceptionMessage = null;
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.createDirectory(path, invalidExceptionMessage));
    String expectedExceptionMessage = "exceptionMessage must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void createDirectoryCatchesAndThrowsStorageException() {
    Path file = tempDir.resolve("not-a-directory");

    try {
      Files.writeString(file, "content");
    } catch (IOException e) {
      throw new StorageException("should not throw", e);
    }

    Path impossibleDirectory = file.resolve("child");
    StorageException exception = assertThrows(
        StorageException.class,
        () -> STORAGE_HELPER.createDirectory(impossibleDirectory, "failed to create directory"));

    assertEquals("failed to create directory", exception.getMessage());
    assertTrue(exception.getCause() instanceof IOException);
  }

  @Test
  public void createDirectoryCreatesNewDirectory() {
    Path path = tempDir.resolve("logs");
    String exceptionMessage = "failed to create directory";

    assertFalse(Files.exists(path));

    STORAGE_HELPER.createDirectory(path, exceptionMessage);

    assertTrue(Files.exists(path));
    assertTrue(Files.isDirectory(path));
  }
}
