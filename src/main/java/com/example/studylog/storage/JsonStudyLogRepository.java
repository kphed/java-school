package com.example.studylog.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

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

  private List<Topic> accessTopicsFile() {
    List<Topic> topics;

    if (Files.exists(topicsFilePath)) {
      topics = new ObjectMapper()
          .readValue(topicsFilePath.toFile(), new TypeReference<List<Topic>>() {
          });
    } else {
      topics = new ArrayList<>();
    }

    return topics;
  }

  private List<StudySession> accessSessionsFile() {
    List<StudySession> sessions;

    if (Files.exists(sessionsFilePath)) {
      sessions = new ObjectMapper()
          .readValue(sessionsFilePath.toFile(), new TypeReference<List<StudySession>>() {
          });
    } else {
      sessions = new ArrayList<>();
    }

    return sessions;
  }
}
