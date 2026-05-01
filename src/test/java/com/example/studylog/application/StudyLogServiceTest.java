package com.example.studylog.application;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class StudyLogServiceTest {

    private StudyLogService newService() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();

        return new StudyLogService(repository);
    }

    @Test
    public void constructorShouldRejectNullRepository() {
        InMemoryStudyLogRepository invalidRepository = null;
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new StudyLogService(invalidRepository));
        String expectedExceptionMessage = "repository must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void addTopicsShouldRejectDuplicateTopic() {
        StudyLogService service = newService();
        String topicName = "test";

        service.addTopic(topicName);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> service.addTopic(topicName));
        String expectedExceptionMessage = "topic must not exist";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void addTopicsAddsNewTopicToList() {
        StudyLogService service = newService();
        String topicName1 = "test1";

        service.addTopic(topicName1);

        List<Topic> topics = service.listTopics();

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

        assertEquals(0, topics.size());
        assertFalse(topics.stream().anyMatch(topic -> topic.name().value().equals(topicName.value())));

        NoSuchElementException exception = assertThrows(NoSuchElementException.class, () -> service.addSession(topicName, minutes, notes, tags));
        String expectedExceptionMessage = "topic must exist for topicName";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void addSessionsAddsNewSessionToList() {

    }

    @Test
    public void listTopicsReturnsTopics() {

    }

    @Test
    public void listSessionsReturnsSessions() {

    }

    @Test
    public void listSessionsForTopicReturnsSessions() {

    }
}
