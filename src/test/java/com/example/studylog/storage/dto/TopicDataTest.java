package com.example.studylog.storage.dto;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class TopicDataTest {
  private static final String STRINGIFIED_UUID = UUID.randomUUID().toString();

  @Test
  public void idRejectsIfNull() {
    String invalidId = null;
    String name = "java";
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> new TopicData(invalidId, name));
    String expectedExceptionMessage = "id must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = { "", " ", "   ", "\t", "\n", "\r\n" })
  public void idRejectsIfBlank(String invalidId) {
    String name = "java";
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new TopicData(invalidId, name));
    String expectedExceptionMessage = "id must not be blank";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void idRejectsIfInvalidUUID() {
    String invalidId = "id";
    String name = "java";
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new TopicData(invalidId, name));
    String expectedExceptionMessage = "id must not be invalid UUID";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void idReturnsValueSetAtConstruction() {
    String id = STRINGIFIED_UUID;
    String name = "java";
    TopicData topicData = new TopicData(id, name);

    assertEquals(id, topicData.id());
  }

  @Test
  public void nameRejectsIfNull() {
    String id = STRINGIFIED_UUID;
    String invalidName = null;
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> new TopicData(id, invalidName));
    String expectedExceptionMessage = "name must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = { "", " ", "   ", "\t", "\n", "\r\n" })
  public void nameRejectsIfBlank(String invalidName) {
    String id = STRINGIFIED_UUID;
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new TopicData(id, invalidName));
    String expectedExceptionMessage = "name must not be blank";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void nameReturnsValueSetAtConstruction() {
    String id = STRINGIFIED_UUID;
    String name = "java";
    TopicData topicData = new TopicData(id, name);

    assertEquals(name, topicData.name());
  }
}
