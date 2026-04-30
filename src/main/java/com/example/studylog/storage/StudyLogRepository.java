package com.example.studylog.storage;

import java.util.List;
import java.util.Optional;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

public interface StudyLogRepository {

    void saveTopic(Topic topic);

    Optional<Topic> findTopicByName(TopicName name);

    List<Topic> listTopics();

    void saveSession(StudySession session);

    List<StudySession> listSessions();

    List<StudySession> listSessionsForTopic(Topic topic);
}
