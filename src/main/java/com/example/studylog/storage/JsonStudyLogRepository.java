package com.example.studylog.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicId;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.dto.TopicData;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class JsonStudyLogRepository implements StudyLogRepository {
  private final Path topicsFilePath;
  private final Path sessionsFilePath;
  private final JsonStorageHelper storageHelper;

  public JsonStudyLogRepository(Path topicsFilePath, Path sessionsFilePath) {
    this(
        topicsFilePath,
        sessionsFilePath,
        new JsonStorageHelper(new ObjectMapper()));
  }

  // Test/internal constructor for injecting JSON storage dependencies.
  JsonStudyLogRepository(Path topicsFilePath, Path sessionsFilePath, JsonStorageHelper storageHelper) {
    Objects.requireNonNull(topicsFilePath, "topicsFilePath must not be null");
    Objects.requireNonNull(sessionsFilePath, "sessionsFilePath must not be null");
    Objects.requireNonNull(storageHelper, "storageHelper must not be null");

    this.topicsFilePath = topicsFilePath;
    this.sessionsFilePath = sessionsFilePath;
    this.storageHelper = storageHelper;

    createTopicsDirectory();
    createSessionsDirectory();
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

  private void createTopicsDirectory() {
    storageHelper.createDirectory(topicsFilePath.getParent(), "failed to create topics directory");
  }

  private void createSessionsDirectory() {
    storageHelper.createDirectory(sessionsFilePath.getParent(), "failed to create sessions directory");
  }

  private List<Topic> readTopicsFile() {
    List<TopicData> topicData = storageHelper.readJsonFile(topicsFilePath, new TypeReference<List<TopicData>>() {
    }, new ArrayList<>(), "failed to read topics file");

    if (topicData.isEmpty()) {
      return new ArrayList<>();
    }

    return topicData.stream()
        .map(data -> {
          TopicId id = new TopicId(UUID.fromString(data.id()));
          TopicName name = new TopicName(data.name());

          return new Topic(id, name);
        })
        .toList();
  }

  private void writeTopicsFile(List<TopicData> topicData) {
    Objects.requireNonNull(topicData);

    storageHelper.writeJsonFile(topicsFilePath, topicData, "failed to write topics file");
  }

  private List<StudySession> readSessionsFile() {
    return storageHelper.readJsonFile(sessionsFilePath, new TypeReference<List<StudySession>>() {
    }, new ArrayList<>(), "failed to read sessions file");
  }
}
