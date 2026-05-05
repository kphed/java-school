package com.example.studylog.storage;

import java.util.List;
import java.util.Optional;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

public class JsonStudyLogRepository implements StudyLogRepository {
  public JsonStudyLogRepository() {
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
}
