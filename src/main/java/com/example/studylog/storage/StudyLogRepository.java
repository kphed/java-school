package com.example.studylog.storage;

import java.util.List;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

public interface StudyLogRepository {

    public void saveTopic(Topic topic);

    public Topic findTopicByName(TopicName name);

    public List<Topic> listTopics();

    public void saveSession(StudySession session);

    public List<StudySession> listSessions();

    public List<StudySession> listSessionsForTopic(Topic topic);
}
