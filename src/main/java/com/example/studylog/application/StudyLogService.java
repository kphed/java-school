package com.example.studylog.application;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.StudyLogRepository;

public class StudyLogService {

    private final StudyLogRepository repository;

    public StudyLogService(StudyLogRepository repository) {
        Objects.requireNonNull(repository);

        this.repository = repository;
    }

    public void addTopic(Topic topic) {
    }

    public void addSession(TopicName topicName, int minutes, String notes, Set<Tag> tags) {
    }

    public List<StudySession> listSessions() {
        return List.of();
    }

    public List<StudySession> findSessionsByTopicName(TopicName topicName) {
        return List.of();
    }

    public StudyLogRepository repository() {
        return this.repository;
    }
}
