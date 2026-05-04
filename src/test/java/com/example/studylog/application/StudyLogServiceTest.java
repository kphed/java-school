package com.example.studylog.application;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class StudyLogServiceTest {

    @Test
    public void constructorShouldRejectNullRepository() {
        InMemoryStudyLogRepository invalidRepository = null;
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new StudyLogService(invalidRepository));
        String expectedExceptionMessage = "repository must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void addTopicsShouldRejectDuplicateTopic() {
        StudyLogService service = newService();
        String topicName = "test";

        service.addTopic(topicName);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.addTopic(topicName));
        String expectedExceptionMessage = "topic must not exist";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void addTopicsAddsNewTopicToList() {
        StudyLogService service = newService();
        String topicName1 = "test1";

        List<Topic> topics = service.listTopics();

        assertEquals(0, topics.size());

        service.addTopic(topicName1);

        topics = service.listTopics();

        assertEquals(1, topics.size());
        assertTrue(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName1)));

        String topicName2 = "test2";

        service.addTopic(topicName2);

        topics = service.listTopics();

        assertEquals(2, topics.size());
        assertTrue(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName1)));
        assertTrue(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName2)));
    }

    @Test
    public void addSessionsRejectsForMissingTopic() {
        StudyLogService service = newService();
        TopicName topicName = new TopicName("test");
        int minutes = 1;
        String notes = "Testing is awesome";
        Set<String> tags = Set.of("tag1", "tag2");
        List<Topic> topics = service.listTopics();

        assertFalse(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName.value())));

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> service.addSession(topicName, minutes, notes, tags));
        String expectedExceptionMessage = "topic must exist for topicName";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void addSessionsAddsNewSessionToList() {
        StudyLogService service = newService();
        TopicName topicName = new TopicName("test");
        int minutes = 1;
        String notes = "Testing is awesome";
        Set<String> tags = Set.of("tag1", "tag2");

        service.addTopic(topicName.value());

        List<Topic> topics = service.listTopics();

        assertTrue(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName.value())));

        List<StudySession> sessions = service.listSessions();

        assertEquals(0, sessions.size());

        service.addSession(topicName, minutes, notes, tags);

        sessions = service.listSessions();

        assertEquals(1, sessions.size());
        assertTrue(sessions.stream().anyMatch(session -> session.topic().name().equals(topicName)));

        service.addSession(topicName, minutes, notes, tags);

        sessions = service.listSessions();

        assertEquals(2, sessions.size());
        assertTrue(sessions.stream().allMatch(session -> session.topic().name().equals(topicName)));
    }

    @Test
    public void addSessionConvertsRawTagsToTags() {
        StudyLogService service = newService();
        TopicName topicName = new TopicName("test");
        int minutes = 1;
        String notes = "Testing is awesome";
        Set<String> tags = Set.of("tag1", "tag2");

        service.addTopic(topicName.value());
        service.addSession(topicName, minutes, notes, tags);

        List<StudySession> sessions = service.listSessions();
        Set<Tag> expectedTags = tags.stream()
                .map(Tag::new)
                .collect(Collectors.toSet());

        assertEquals(sessions.getFirst().tags(), expectedTags);
    }

    @Test
    public void listTopicsReturnsTopics() {
        StudyLogService service = newService();
        String topicName1 = "test1";
        String topicName2 = "test2";

        service.addTopic(topicName1);
        service.addTopic(topicName2);

        List<Topic> topics = service.listTopics();

        assertTrue(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName1)));
        assertTrue(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName2)));
    }

    @Test
    public void listSessionsReturnsSessions() {
        StudyLogService service = newService();
        TopicName topicName = new TopicName("test");
        int minutes = 1;
        String notes = "Testing is awesome";
        Set<String> tags = Set.of("tag1", "tag2");

        service.addTopic(topicName.value());
        service.addSession(topicName, minutes, notes, tags);
        service.addSession(topicName, minutes, notes, tags);

        List<StudySession> sessions = service.listSessions();

        assertEquals(2, sessions.size());
        assertTrue(sessions.stream().allMatch(session -> session.topic().name().equals(topicName)));
    }

    @Test
    public void listSessionsForTopicRejectsIfTopicDoesNotExist() {
        StudyLogService service = newService();

        assertEquals(0, service.listTopics().size());

        TopicName invalidTopicName = new TopicName("test");
        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> service.listSessionsForTopic(invalidTopicName));
        String expectedExceptionMessage = "topic must exist for topicName";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void listSessionsForTopicReturnsSessionsOnlyForTheSpecifiedTopicName() {
        StudyLogService service = newService();
        TopicName topicName1 = new TopicName("test1");
        TopicName topicName2 = new TopicName("test2");
        int minutes = 1;
        String notes = "Testing is awesome";
        Set<String> tags = Set.of("tag1", "tag2");

        service.addTopic(topicName1.value());
        service.addTopic(topicName2.value());
        service.addSession(topicName1, minutes, notes, tags);
        service.addSession(topicName1, minutes, notes, tags);
        service.addSession(topicName2, minutes, notes, tags);

        List<StudySession> sessions = service.listSessionsForTopic(topicName1);

        assertEquals(2, sessions.size());
        assertTrue(sessions.stream().allMatch(session -> session.topic().name().equals(topicName1)));

        sessions = service.listSessionsForTopic(topicName2);

        assertEquals(1, sessions.size());
        assertEquals(sessions.getLast().topic().name(), topicName2);
    }

    private StudyLogService newService() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();

        return new StudyLogService(repository);
    }
}
