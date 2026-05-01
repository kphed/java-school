package com.example.studylog.application;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.StudyLogRepository;

public class StudyLogService {

    private final StudyLogRepository repository;

    public StudyLogService(StudyLogRepository repository) {
        Objects.requireNonNull(repository, "repository must not be null");

        this.repository = repository;
    }

    public Topic addTopic(String name) {
        if (repository.findTopicByName(new TopicName(name)).isPresent()) {
            throw new IllegalArgumentException("topic must not exist");
        }

        Topic topic = new Topic(name);

        repository.saveTopic(topic);

        return topic;
    }

    public StudySession addSession(TopicName topicName, int minutes, String notes, Set<String> tags) {
        Optional<Topic> topic = repository.findTopicByName(topicName);

        if (topic.isEmpty()) {
            throw new NoSuchElementException("topic must exist for topicName");
        }

        Set<Tag> tagsSet = tags.stream().map(tag -> new Tag(tag)).collect(Collectors.toSet());
        StudySession session = new StudySession(topic.get(), minutes, notes, tagsSet);

        repository.saveSession(session);

        return session;
    }

    public List<Topic> listTopics() {
        return repository.listTopics();
    }

    public List<StudySession> listSessions() {
        return repository.listSessions();
    }

    public List<StudySession> listSessionsForTopic(TopicName topicName) {
        Topic topic = repository.findTopicByName(topicName)
                .orElseThrow(() -> new NoSuchElementException("topic must exist for topicName"));

        return repository.listSessionsForTopic(topic);
    }
}
