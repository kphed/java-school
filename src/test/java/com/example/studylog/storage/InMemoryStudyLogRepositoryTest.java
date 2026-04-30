package com.example.studylog.storage;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;

public class InMemoryStudyLogRepositoryTest {

    private static StudySession newStudySession(String topicName) {
        return new StudySession(
                new Topic(topicName),
                1,
                topicName + " is awesome!",
                Set.of(new Tag("language")));
    }

    @Test
    public void saveTopicSetsTopicByTopicName() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Topic topic = new Topic("TEST");

        repository.saveTopic(topic);

        assertEquals(topic, repository.findTopicByName(topic.name()).orElseThrow());
    }

    @Test
    public void findTopicByNameReturnsEmptyIfTopicDoesNotExist() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Optional<Topic> foundTopic = repository.findTopicByName(new TopicName("Java"));

        assertTrue(foundTopic.isEmpty());
    }

    @Test
    public void findTopicByNameReturnsTopicIfTopicExists() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Topic topic = new Topic("Java");

        repository.saveTopic(topic);

        Optional<Topic> foundTopic = repository.findTopicByName(new TopicName(topic.name().value()));

        assertTrue(foundTopic.isPresent());
        assertEquals(topic, foundTopic.orElseThrow());
    }

    @Test
    public void findTopicByNormalizedNameReturnsTopicIfTopicExists() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Topic topic = new Topic("Java");

        repository.saveTopic(topic);

        List<String> unnormalizedNames = List.of("JAVA", "   java ", "jAvA");

        unnormalizedNames.forEach(unnormalizedName -> {
            Optional<Topic> foundTopic = repository.findTopicByName(new TopicName(unnormalizedName));

            assertTrue(foundTopic.isPresent());
            assertEquals(topic, foundTopic.orElseThrow());
        });
    }

    @Test
    public void listTopicsReturnsTopics() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Topic topic1 = new Topic("Hello");
        Topic topic2 = new Topic("World");

        repository.saveTopic(topic1);
        repository.saveTopic(topic2);

        List<Topic> topicsCopy = repository.listTopics();

        assertTrue(topicsCopy.contains(topic1));
        assertTrue(topicsCopy.contains(topic2));
    }

    @Test
    public void listTopicsReturnsUnmodifiableList() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Topic topic = new Topic("Java");

        repository.saveTopic(topic);

        List<Topic> topics = repository.listTopics();

        assertThrows(UnsupportedOperationException.class, topics::clear);
    }

    @Test
    public void saveSessionAddsNewSession() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        StudySession session = newStudySession("Java");
        List<StudySession> sessions = repository.listSessions();

        assertFalse(sessions.contains(session));

        repository.saveSession(session);

        sessions = repository.listSessions();

        assertTrue(sessions.contains(session));
    }

    @Test
    public void saveSessionDoesNotAddDuplicateSession() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        StudySession session = newStudySession("Java");

        repository.saveSession(session);
        repository.saveSession(session);

        List<StudySession> sessions = repository.listSessions();

        assertTrue(sessions.contains(session));
        assertEquals(1, sessions.size());
    }

    @Test
    public void listSessionsReturnsSessions() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        StudySession javaSession = newStudySession("Java");
        StudySession soliditySession = newStudySession("Solidity");

        repository.saveSession(javaSession);
        repository.saveSession(soliditySession);

        List<StudySession> sessions = repository.listSessions();

        assertEquals(2, sessions.size());
        assertTrue(sessions.contains(javaSession));
        assertTrue(sessions.contains(soliditySession));
    }

    @Test
    public void listSessionsReturnsUnmodifiableList() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        StudySession session = newStudySession("Java");

        repository.saveSession(session);

        List<StudySession> sessions = repository.listSessions();

        assertThrows(UnsupportedOperationException.class, sessions::clear);
    }

    @Test
    public void listSessionsForTopicReturnsOnlyMatchingSessions() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        Topic java = new Topic("Java");
        Topic solidity = new Topic("Solidity");
        StudySession javaSession = new StudySession(java, 1, "Java is awesome!", Set.of(new Tag("language")));
        StudySession soliditySession = new StudySession(
                solidity,
                1,
                "Solidity is awesome!",
                Set.of(new Tag("blockchain")));

        repository.saveSession(javaSession);
        repository.saveSession(soliditySession);

        List<StudySession> sessions = repository.listSessionsForTopic(java);

        assertEquals(1, sessions.size());
        assertTrue(sessions.contains(javaSession));
        assertFalse(sessions.contains(soliditySession));
    }

    @Test
    public void listSessionsForTopicReturnsUnmodifiableList() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        StudySession session = newStudySession("Java");

        repository.saveSession(session);

        List<StudySession> sessions = repository.listSessionsForTopic(session.topic());

        assertThrows(UnsupportedOperationException.class, sessions::clear);
    }
}
