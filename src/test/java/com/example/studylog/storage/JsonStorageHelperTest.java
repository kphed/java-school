package com.example.studylog.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.example.studylog.domain.Topic;
import com.example.studylog.storage.dto.TopicData;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class JsonStorageHelperTest {
  private static final JsonStorageHelper STORAGE_HELPER = new JsonStorageHelper(new ObjectMapper());

  @TempDir
  Path tempDir;

  @Test
  public void constructorRejectsNullObjectMapper() {
    ObjectMapper invalidObjectMapper = null;
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> new JsonStorageHelper(invalidObjectMapper));
    String expectedExceptionMessage = "objectMapper must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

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

  @Test
  public void readJsonFileRejectsNullPathArg() {
    Path invalidPath = null;
    TypeReference<List<Topic>> type = new TypeReference<List<Topic>>() {
    };
    List<Topic> defaultValue = new ArrayList<>();
    String exceptionMessage = "failed to read JSON file";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.readJsonFile(invalidPath, type, defaultValue, exceptionMessage));
    String expectedExceptionMessage = "path must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void readJsonFileRejectsNullTypeArg() {
    Path invalidPath = tempDir.resolve("logs");
    TypeReference<List<Topic>> invalidType = null;
    List<Topic> defaultValue = new ArrayList<>();
    String exceptionMessage = "failed to read JSON file";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.readJsonFile(invalidPath, invalidType, defaultValue, exceptionMessage));
    String expectedExceptionMessage = "type must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void readJsonFileRejectsNullDefaultValueArg() {
    Path invalidPath = tempDir.resolve("logs");
    TypeReference<List<Topic>> type = new TypeReference<List<Topic>>() {
    };
    List<Topic> invalidDefaultValue = null;
    String exceptionMessage = "failed to read JSON file";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.readJsonFile(invalidPath, type, invalidDefaultValue, exceptionMessage));
    String expectedExceptionMessage = "defaultValue must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void readJsonFileRejectsNullExceptionMessageArg() {
    Path invalidPath = tempDir.resolve("logs");
    TypeReference<List<Topic>> type = new TypeReference<List<Topic>>() {
    };
    List<Topic> defaultValue = new ArrayList<>();
    String invalidExceptionMessage = null;
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.readJsonFile(invalidPath, type, defaultValue, invalidExceptionMessage));
    String expectedExceptionMessage = "exceptionMessage must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void readJsonFileCatchesAndThrowsStorageException() throws IOException {
    Path path = tempDir.resolve("broken.json");

    Files.writeString(path, "{ not valid json");

    TypeReference<List<Topic>> type = new TypeReference<List<Topic>>() {
    };
    List<Topic> defaultValue = new ArrayList<>();
    String exceptionMessage = "failed to read JSON file";
    StorageException exception = assertThrows(
        StorageException.class,
        () -> STORAGE_HELPER.readJsonFile(path, type, defaultValue, exceptionMessage));

    assertEquals(exceptionMessage, exception.getMessage());
    assertTrue(exception.getCause() instanceof JacksonException);
  }

  @Test
  public void readJsonFileReturnsDefaultValueIfFileDoesNotExist() {
    Path path = tempDir.resolve("topics.json");
    TypeReference<List<TopicData>> type = new TypeReference<List<TopicData>>() {
    };
    List<TopicData> defaultValue = List.of(new TopicData(UUID.randomUUID().toString(), "java"));
    String exceptionMessage = "failed to read JSON file";

    List<TopicData> value = STORAGE_HELPER.readJsonFile(path, type, defaultValue, exceptionMessage);

    assertEquals(defaultValue, value);
  }

  @Test
  public void readJsonFileReturnsParsedJSONData() throws IOException {
    Path path = tempDir.resolve("topics.json");
    String id = UUID.randomUUID().toString();
    String name = "java";

    Files.writeString(path, """
        [{ "id": "%s", "name": "%s" }]
          """.formatted(id, name));

    TypeReference<List<TopicData>> type = new TypeReference<List<TopicData>>() {
    };
    List<TopicData> defaultValue = new ArrayList<>();
    String exceptionMessage = "failed to read JSON file";
    List<TopicData> value = STORAGE_HELPER.readJsonFile(path, type, defaultValue, exceptionMessage);
    List<TopicData> expectedValue = List.of(new TopicData(id, name));

    assertEquals(expectedValue, value);
  }

  @Test
  public void writeJsonFileRejectsNullPathArg() {
    Path invalidPath = null;
    List<Topic> data = new ArrayList<>();
    String exceptionMessage = "failed to write JSON file";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.writeJsonFile(invalidPath, data, exceptionMessage));
    String expectedExceptionMessage = "path must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void writeJsonFileRejectsNullDataArg() {
    Path path = tempDir.resolve("logs");
    List<Topic> invalidData = null;
    String exceptionMessage = "failed to write JSON file";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.writeJsonFile(path, invalidData, exceptionMessage));
    String expectedExceptionMessage = "data must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void writeJsonFileRejectsNullExceptionMessageArg() {
    Path path = tempDir.resolve("logs");
    List<Topic> data = new ArrayList<>();
    String invalidExceptionMessage = null;
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> STORAGE_HELPER.writeJsonFile(path, data, invalidExceptionMessage));
    String expectedExceptionMessage = "exceptionMessage must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void writeJsonFileCatchesAndThrowsStorageException() throws IOException {
    Path fileParent = tempDir.resolve("not-a-directory");

    Files.writeString(fileParent, "content");

    Path impossiblePath = fileParent.resolve("data.json");
    List<Topic> data = new ArrayList<>();
    String exceptionMessage = "failed to write JSON file";
    StorageException exception = assertThrows(
        StorageException.class,
        () -> STORAGE_HELPER.writeJsonFile(impossiblePath, data, exceptionMessage));

    assertEquals(exceptionMessage, exception.getMessage());
    assertTrue(exception.getCause() instanceof JacksonException);
  }

  @Test
  public void writeJsonFileWritesDataToDisk() {
    Path path = tempDir.resolve("topics.json");
    String id = UUID.randomUUID().toString();
    String name = "java";
    List<TopicData> data = new ArrayList<>();

    data.add(new TopicData(id, name));
    STORAGE_HELPER.writeJsonFile(path, data, name);

    TypeReference<List<TopicData>> type = new TypeReference<List<TopicData>>() {
    };
    List<TopicData> defaultValue = new ArrayList<>();
    String exceptionMessage = "failed to read JSON file";

    assertEquals(data, STORAGE_HELPER.readJsonFile(path, type, defaultValue, exceptionMessage));
  }

  @Test
  public void writeJsonFileCreatesFileIfItDoesNotExist() {
    Path path = tempDir.resolve("topics.json");
    List<TopicData> data = List.of(new TopicData(UUID.randomUUID().toString(), "java"));
    String exceptionMessage = "failed to write JSON file";

    assertFalse(Files.exists(path));

    STORAGE_HELPER.writeJsonFile(path, data, exceptionMessage);

    assertTrue(Files.exists(path));
  }
}
