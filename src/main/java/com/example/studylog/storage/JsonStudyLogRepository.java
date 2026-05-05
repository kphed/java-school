package com.example.studylog.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class JsonStudyLogRepository implements StudyLogRepository {
  private final Path topicsFilePath;
  private final Path sessionsFilePath;

  public JsonStudyLogRepository(Path topicsFilePath, Path sessionsFilePath) {
    this.topicsFilePath = topicsFilePath;
    this.sessionsFilePath = sessionsFilePath;
  }

  @Override
  public void saveTopic(Topic topic) {
  }

  @Override
  public Optional<Topic> findTopicByName(TopicName name) {
    return Optional.ofNullable(null);
  }

  @Override
  public List<Topic> listTopics() {
    return List.of();
  }

  @Override
  public void saveSession(StudySession session) {
  }

  @Override
  public List<StudySession> listSessions() {
    return List.of();
  }

  @Override
  public List<StudySession> listSessionsForTopic(Topic topic) {
    return List.of();
  }

  private <T> T readJsonFile(Path path, TypeReference<T> type, T defaultValue, String exceptionMessage) {
    if (!Files.exists(path)) {
      return defaultValue;
    }

    try {
      return new ObjectMapper().readValue(path.toFile(), type);
    } catch (JacksonException e) {
      throw new StorageException(exceptionMessage, e);
    }
  }

  private List<Topic> readTopicsFile() {
    return readJsonFile(topicsFilePath, new TypeReference<List<Topic>>() {
    }, new ArrayList<>(), "failed to read topics file");
  }

  private List<StudySession> readSessionsFile() {
    return readJsonFile(sessionsFilePath, new TypeReference<List<StudySession>>() {
    }, new ArrayList<>(), "failed to read sessions file");
  }
}
