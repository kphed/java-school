package com.example.studylog.storage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.StudySessionId;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

public class InMemoryStudyLogRepository implements StudyLogRepository {

    private final Map<String, Topic> topics = new HashMap<>();
    private final List<StudySession> sessions = new ArrayList<>();

    @Override
    public void saveTopic(Topic topic) {
        Objects.requireNonNull(topic, "topic must not be null");

        topics.put(topic.id().value().toString(), topic);
    }

    @Override
    public Optional<Topic> findTopicByName(TopicName name) {
        Objects.requireNonNull(name, "name must not be null");

        return topics.values().stream().filter(topic -> topic.name().lookupKey().equals(name.lookupKey())).findFirst();
    }

    @Override
    public List<Topic> listTopics() {
        return List.copyOf(topics.values());
    }

    @Override
    public void saveSession(StudySession session) {
        Objects.requireNonNull(session, "session must not be null");

        StudySessionId sessionId = session.id();
        int sessionsSize = sessions.size();

        for (int index = 0; index < sessionsSize; index++) {
            if (sessions.get(index).id().equals(sessionId)) {
                sessions.set(index, session);

                return;
            }
        }

        sessions.add(session);
    }

    @Override
    public List<StudySession> listSessions() {
        return List.copyOf(sessions);
    }

    @Override
    public List<StudySession> listSessionsForTopic(Topic topic) {
        Objects.requireNonNull(topic, "topic must not be null");

        return sessions.stream().filter(session -> session.topic().id().equals(topic.id())).toList();
    }
}
