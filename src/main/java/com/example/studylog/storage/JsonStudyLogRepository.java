package com.example.studylog.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.StudySessionId;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicId;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.dto.StudySessionData;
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
    Objects.requireNonNull(topic, "topic must not be null");

    ArrayList<Topic> savedTopics = new ArrayList<>(readTopicsFile());

    // Return early if the topic already exists.
    if (savedTopics.stream().anyMatch(savedTopic -> savedTopic.name().lookupKey().equals(topic.name().lookupKey()))) {
      return;
    }

    savedTopics.add(topic);

    List<TopicData> topicData = savedTopics.stream()
        .map(savedTopic -> {
          String id = savedTopic.id().value().toString();
          String name = savedTopic.name().value();

          return new TopicData(id, name);
        })
        .toList();

    writeTopicsFile(topicData);
  }

  @Override
  public Optional<Topic> findTopicByName(TopicName name) {
    Objects.requireNonNull(name, "name must not be null");

    List<Topic> savedTopics = readTopicsFile();

    return savedTopics.stream().filter(savedTopic -> savedTopic.name().equals(name)).findAny();
  }

  @Override
  public List<Topic> listTopics() {
    return readTopicsFile();
  }

  @Override
  public void saveSession(StudySession session) {
  }

  @Override
  public List<StudySession> listSessions() {
    return readSessionsFile();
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
    List<StudySessionData> sessionData = storageHelper.readJsonFile(sessionsFilePath,
        new TypeReference<List<StudySessionData>>() {
        }, new ArrayList<>(), "failed to read sessions file");

    if (sessionData.isEmpty()) {
      return new ArrayList<>();
    }

    List<Topic> existingTopics = listTopics();

    return sessionData.stream()
        .map(data -> {
          StudySessionId id = new StudySessionId(UUID.fromString(data.id()));
          UUID topicId = UUID.fromString(data.topicId());
          Topic topic = existingTopics.stream().filter(existingTopic -> existingTopic.id().value().equals(topicId))
              .findFirst().orElseThrow(() -> new StorageException(
                  "failed to read sessions file: topic does not exist for session topicId " + data.topicId()));
          int minutes = data.minutes();
          String notes = data.notes();
          Set<Tag> tags = data.tags().stream().map(Tag::new).collect(Collectors.toSet());

          return new StudySession(id, data.status(), topic, minutes, notes, tags);
        })
        .toList();
  }
}
