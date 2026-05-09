package com.example.studylog.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.studylog.config.annotations.SessionsFilePath;
import com.example.studylog.config.annotations.TopicsFilePath;
import com.example.studylog.domain.SessionStatus;
import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.StudySessionId;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicId;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.dto.StudySessionData;
import com.example.studylog.storage.dto.TopicData;
import com.google.inject.Inject;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class JsonStudyLogRepository implements StudyLogRepository {
  private final Path topicsFilePath;
  private final Path sessionsFilePath;
  private final JsonStorageHelper storageHelper;

  @Inject
  public JsonStudyLogRepository(@TopicsFilePath Path topicsFilePath, @SessionsFilePath Path sessionsFilePath) {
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

    ArrayList<Topic> topics = new ArrayList<>(readTopicsFile());
    int indexOfExistingTopic = -1;
    int size = topics.size();
    TopicId topicId = topic.id();

    for (int index = 0; index < size; index++) {
      if (topics.get(index).id().equals(topicId)) {
        indexOfExistingTopic = index;

        break;
      }
    }

    // Overwrite topic if it already exists.
    if (indexOfExistingTopic >= 0) {
      topics.set(indexOfExistingTopic, topic);
    } else {
      topics.add(topic);
    }

    writeTopicsFile(topics);
  }

  @Override
  public Optional<Topic> findTopicByName(TopicName name) {
    Objects.requireNonNull(name, "name must not be null");

    List<Topic> topics = readTopicsFile();

    return topics.stream().filter(savedTopic -> savedTopic.name().lookupKey().equals(name.lookupKey())).findAny();
  }

  @Override
  public List<Topic> listTopics() {
    return readTopicsFile();
  }

  @Override
  public void saveSession(StudySession session) {
    Objects.requireNonNull(session, "session must not be null");

    ArrayList<StudySession> sessions = new ArrayList<>(readSessionsFile());
    int indexOfExistingSession = -1;
    int size = sessions.size();
    StudySessionId sessionId = session.id();

    for (int index = 0; index < size; index++) {
      if (sessions.get(index).id().equals(sessionId)) {
        indexOfExistingSession = index;

        break;
      }
    }

    // Overwrite session if it already exists.
    if (indexOfExistingSession >= 0) {
      sessions.set(indexOfExistingSession, session);
    } else {
      sessions.add(session);
    }

    writeSessionsFile(sessions);
  }

  @Override
  public List<StudySession> listSessions() {
    return readSessionsFile();
  }

  @Override
  public List<StudySession> listSessionsForTopic(Topic topic) {
    Objects.requireNonNull(topic, "topic must not be null");

    List<StudySession> sessions = readSessionsFile();

    return sessions.stream().filter(session -> session.topic().id().equals(topic.id())).toList();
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

    return toTopics(topicData);
  }

  private void writeTopicsFile(List<Topic> topics) {
    Objects.requireNonNull(topics, "topics must not be null");

    storageHelper.writeJsonFile(topicsFilePath, toTopicData(topics), "failed to write topics file");
  }

  private void writeSessionsFile(List<StudySession> sessions) {
    Objects.requireNonNull(sessions, "sessions must not be null");

    storageHelper.writeJsonFile(sessionsFilePath, toSessionData(sessions), "failed to write sessions file");
  }

  private List<StudySession> readSessionsFile() {
    List<StudySessionData> sessionData = storageHelper.readJsonFile(sessionsFilePath,
        new TypeReference<List<StudySessionData>>() {
        }, new ArrayList<>(), "failed to read sessions file");

    if (sessionData.isEmpty()) {
      return new ArrayList<>();
    }

    return toSessions(sessionData, readTopicsFile());
  }

  private List<Topic> toTopics(List<TopicData> topicData) {
    Objects.requireNonNull(topicData, "topicData must not be null");

    return topicData.stream()
        .map(data -> {
          TopicId id = new TopicId(UUID.fromString(data.id()));
          TopicName name = new TopicName(data.name());

          return new Topic(id, name);
        })
        .toList();
  }

  private List<TopicData> toTopicData(List<Topic> topics) {
    Objects.requireNonNull(topics, "topics must not be null");

    return topics.stream()
        .map(savedTopic -> {
          String id = savedTopic.id().value().toString();
          String name = savedTopic.name().value();

          return new TopicData(id, name);
        })
        .toList();
  }

  private List<StudySession> toSessions(List<StudySessionData> sessionData, List<Topic> existingTopics) {
    Objects.requireNonNull(sessionData, "sessionData must not be null");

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

  private List<StudySessionData> toSessionData(List<StudySession> sessions) {
    Objects.requireNonNull(sessions, "sessions must not be null");

    return sessions.stream()
        .map(session -> {
          String id = session.id().value().toString();
          SessionStatus status = session.status();
          String topicId = session.topic().id().value().toString();
          int minutes = session.minutes();
          String notes = session.notes();
          Set<String> tags = session.tags().stream().map(Tag::value)
              .collect(Collectors.toSet());

          return new StudySessionData(id, status, topicId, minutes, notes, tags);
        })
        .toList();
  }
}
