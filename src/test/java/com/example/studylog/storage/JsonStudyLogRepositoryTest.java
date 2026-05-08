package com.example.studylog.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.example.studylog.domain.SessionStatus;
import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.StudySessionId;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.Topic;
import com.example.studylog.domain.TopicId;
import com.example.studylog.domain.TopicName;

import tools.jackson.databind.ObjectMapper;

public class JsonStudyLogRepositoryTest {
  private static record JsonStudyLogRepositoryFixture(
      Path topicsFilePath,
      Path sessionsFilePath,
      JsonStorageHelper storageHelper,
      JsonStudyLogRepository logRepository) {
  };

  @TempDir
  Path tempDir;

  @Test
  public void constructorRejectsNullTopicsFilePath() {
    Path invalidTopicsFilePath = null;
    Path sessionsFilePath = getSessionsFilePath();
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(invalidTopicsFilePath, sessionsFilePath, storageHelper));
    String expectedExceptionMessage = "topicsFilePath must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorRejectsNullSessionsFilePath() {
    Path topicsFilePath = getTopicsFilePath();
    Path invalidSessionsFilePath = null;
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(topicsFilePath, invalidSessionsFilePath, storageHelper));
    String expectedExceptionMessage = "sessionsFilePath must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorRejectsNullStorageHelper() {
    Path topicsFilePath = getTopicsFilePath();
    Path sessionsFilePath = getSessionsFilePath();
    JsonStorageHelper invalidStorageHelper = null;
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> new JsonStudyLogRepository(topicsFilePath, sessionsFilePath, invalidStorageHelper));
    String expectedExceptionMessage = "storageHelper must not be null";

    assertEquals(expectedExceptionMessage, exception.getMessage());
  }

  @Test
  public void constructorCreatesTopicsDirectory() {
    assertFalse(Files.isDirectory(getTopicsFilePath().getParent()));

    JsonStudyLogRepositoryFixture fixture = newLogRepository();
    Path topicsDirectory = fixture.topicsFilePath().getParent();

    assertTrue(Files.isDirectory(topicsDirectory));
  }

  @Test
  public void constructorCreatesSessionsDirectory() {
    assertFalse(Files.isDirectory(getSessionsFilePath().getParent()));

    JsonStudyLogRepositoryFixture fixture = newLogRepository();
    Path sessionsDirectory = fixture.sessionsFilePath().getParent();

    assertTrue(Files.isDirectory(sessionsDirectory));
  }

  @Test
  public void saveTopicSetsTopic() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic topic = new Topic("TEST");

    repository.saveTopic(topic);

    assertTopicEquals(topic, repository.findTopicByName(topic.name()).orElseThrow());
  }

  @Test
  public void saveTopicOverwritesTopicWithSameId() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    TopicId topicId = new TopicId(UUID.randomUUID());
    Topic topic = new Topic(topicId, new TopicName("Java"));
    Topic updatedTopic = new Topic(topicId, new TopicName("Advanced Java"));

    repository.saveTopic(topic);
    repository.saveTopic(updatedTopic);

    List<Topic> topics = repository.listTopics();

    assertEquals(1, topics.size());
    assertTopicEquals(updatedTopic, topics.getFirst());
    assertTrue(repository.findTopicByName(topic.name()).isEmpty());
    assertTopicEquals(updatedTopic, repository.findTopicByName(updatedTopic.name()).orElseThrow());
  }

  @Test
  public void findTopicByNameReturnsEmptyIfTopicDoesNotExist() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Optional<Topic> foundTopic = repository.findTopicByName(new TopicName("Java"));

    assertTrue(foundTopic.isEmpty());
  }

  @Test
  public void findTopicByNameReturnsTopicIfTopicExists() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic topic = new Topic("Java");

    repository.saveTopic(topic);

    Optional<Topic> foundTopic = repository.findTopicByName(new TopicName(topic.name().value()));

    assertTrue(foundTopic.isPresent());
    assertTopicEquals(topic, foundTopic.orElseThrow());
  }

  @Test
  public void findTopicByNormalizedNameReturnsTopicIfTopicExists() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic topic = new Topic("Java");

    repository.saveTopic(topic);

    List<String> unnormalizedNames = List.of("JAVA", "   java ", "jAvA");

    unnormalizedNames.forEach(unnormalizedName -> {
      Optional<Topic> foundTopic = repository.findTopicByName(new TopicName(unnormalizedName));

      assertTrue(foundTopic.isPresent());
      assertTopicEquals(topic, foundTopic.orElseThrow());
    });
  }

  @Test
  public void listTopicsReturnsTopics() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic topic1 = new Topic("Hello");
    Topic topic2 = new Topic("World");

    repository.saveTopic(topic1);
    repository.saveTopic(topic2);

    List<Topic> topics = repository.listTopics();

    assertTrue(hasTopic(topics, topic1));
    assertTrue(hasTopic(topics, topic2));
  }

  @Test
  public void listTopicsReturnsUnmodifiableList() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic topic = new Topic("Java");

    repository.saveTopic(topic);

    List<Topic> topics = repository.listTopics();

    assertThrows(UnsupportedOperationException.class, topics::clear);
  }

  @Test
  public void savedTopicCanBeLoadedByFreshRepository() {
    JsonStudyLogRepositoryFixture fixture = newLogRepository();
    JsonStudyLogRepository repository = fixture.logRepository();
    Topic topic = new Topic("Java");

    repository.saveTopic(topic);

    JsonStudyLogRepository freshRepository = newLogRepository(fixture.topicsFilePath(), fixture.sessionsFilePath());

    assertTopicEquals(topic, freshRepository.findTopicByName(topic.name()).orElseThrow());
  }

  @Test
  public void saveSessionAddsNewSession() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    StudySession session = newStudySession("Java");
    List<StudySession> sessions = repository.listSessions();

    repository.saveTopic(session.topic());

    assertFalse(hasStudySession(sessions, session));

    repository.saveSession(session);

    sessions = repository.listSessions();

    assertTrue(hasStudySession(sessions, session));
  }

  @Test
  public void saveSessionDoesNotAddDuplicateSession() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    StudySession session = newStudySession("Java");

    repository.saveTopic(session.topic());
    repository.saveSession(session);
    repository.saveSession(session);

    List<StudySession> sessions = repository.listSessions();

    assertTrue(hasStudySession(sessions, session));
    assertEquals(1, sessions.size());
  }

  @Test
  public void saveSessionOverwritesSessionWithSameId() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic topic = new Topic("Java");
    StudySessionId sessionId = new StudySessionId(UUID.randomUUID());
    StudySession session = new StudySession(
        sessionId,
        SessionStatus.PLANNED,
        topic,
        1,
        "Java is awesome!",
        Set.of(new Tag("language")));
    StudySession updatedSession = new StudySession(
        sessionId,
        SessionStatus.STARTED,
        topic,
        2,
        "Java records are awesome!",
        Set.of(new Tag("backend")));

    repository.saveTopic(topic);
    repository.saveSession(session);
    repository.saveSession(updatedSession);

    List<StudySession> sessions = repository.listSessions();

    assertEquals(1, sessions.size());
    assertStudySessionEquals(updatedSession, sessions.getFirst());
  }

  @Test
  public void listSessionsReturnsSessions() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    StudySession javaSession = newStudySession("Java");
    StudySession soliditySession = newStudySession("Solidity");

    repository.saveTopic(javaSession.topic());
    repository.saveTopic(soliditySession.topic());
    repository.saveSession(javaSession);
    repository.saveSession(soliditySession);

    List<StudySession> sessions = repository.listSessions();

    assertEquals(2, sessions.size());
    assertTrue(hasStudySession(sessions, javaSession));
    assertTrue(hasStudySession(sessions, soliditySession));
  }

  @Test
  public void listSessionsReturnsUnmodifiableList() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    StudySession session = newStudySession("Java");

    repository.saveTopic(session.topic());
    repository.saveSession(session);

    List<StudySession> sessions = repository.listSessions();

    assertThrows(UnsupportedOperationException.class, sessions::clear);
  }

  @Test
  public void listSessionsForTopicReturnsOnlyMatchingSessions() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    Topic java = new Topic("Java");
    Topic solidity = new Topic("Solidity");
    StudySession javaSession = new StudySession(java, 1, "Java is awesome!", Set.of(new Tag("language")));
    StudySession soliditySession = new StudySession(
        solidity,
        1,
        "Solidity is awesome!",
        Set.of(new Tag("blockchain")));

    repository.saveTopic(java);
    repository.saveTopic(solidity);
    repository.saveSession(javaSession);
    repository.saveSession(soliditySession);

    List<StudySession> sessions = repository.listSessionsForTopic(java);

    assertEquals(1, sessions.size());
    assertTrue(hasStudySession(sessions, javaSession));
    assertFalse(hasStudySession(sessions, soliditySession));
  }

  @Test
  public void listSessionsForTopicReturnsUnmodifiableList() {
    JsonStudyLogRepository repository = newLogRepository().logRepository();
    StudySession session = newStudySession("Java");

    repository.saveTopic(session.topic());
    repository.saveSession(session);

    List<StudySession> sessions = repository.listSessionsForTopic(session.topic());

    assertThrows(UnsupportedOperationException.class, sessions::clear);
  }

  @Test
  public void savedSessionCanBeLoadedByFreshRepository() {
    JsonStudyLogRepositoryFixture fixture = newLogRepository();
    JsonStudyLogRepository repository = fixture.logRepository();
    StudySession session = newStudySession("Java");

    repository.saveTopic(session.topic());
    repository.saveSession(session);

    JsonStudyLogRepository freshRepository = newLogRepository(fixture.topicsFilePath(), fixture.sessionsFilePath());
    List<StudySession> sessions = freshRepository.listSessions();

    assertEquals(1, sessions.size());
    assertStudySessionEquals(session, sessions.getFirst());
  }

  private JsonStudyLogRepositoryFixture newLogRepository() {
    Path topicsFilePath = getTopicsFilePath();
    Path sessionsFilePath = getSessionsFilePath();
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());

    return new JsonStudyLogRepositoryFixture(topicsFilePath, sessionsFilePath, storageHelper,
        new JsonStudyLogRepository(topicsFilePath, sessionsFilePath, storageHelper));
  }

  private JsonStudyLogRepository newLogRepository(Path topicsFilePath, Path sessionsFilePath) {
    JsonStorageHelper storageHelper = new JsonStorageHelper(new ObjectMapper());

    return new JsonStudyLogRepository(topicsFilePath, sessionsFilePath, storageHelper);
  }

  private Path getTopicsFilePath() {
    return tempDir.resolve("logs").resolve("topics.json");
  }

  private Path getSessionsFilePath() {
    return tempDir.resolve("logs").resolve("sessions.json");
  }

  private static StudySession newStudySession(String topicName) {
    return new StudySession(
        new Topic(topicName),
        1,
        topicName + " is awesome!",
        Set.of(new Tag("language")));
  }

  private static boolean hasTopic(List<Topic> topics, Topic expectedTopic) {
    return topics.stream().anyMatch(topic -> topic.id().equals(expectedTopic.id())
        && topic.name().equals(expectedTopic.name()));
  }

  private static boolean hasStudySession(List<StudySession> sessions, StudySession expectedSession) {
    return sessions.stream().anyMatch(session -> session.id().equals(expectedSession.id())
        && session.status().equals(expectedSession.status())
        && session.topic().id().equals(expectedSession.topic().id())
        && session.topic().name().equals(expectedSession.topic().name())
        && session.minutes() == expectedSession.minutes()
        && session.notes().equals(expectedSession.notes())
        && session.tags().equals(expectedSession.tags()));
  }

  private static void assertTopicEquals(Topic expectedTopic, Topic topic) {
    assertEquals(expectedTopic.id(), topic.id());
    assertEquals(expectedTopic.name(), topic.name());
  }

  private static void assertStudySessionEquals(StudySession expectedSession, StudySession session) {
    assertEquals(expectedSession.id(), session.id());
    assertEquals(expectedSession.status(), session.status());
    assertTopicEquals(expectedSession.topic(), session.topic());
    assertEquals(expectedSession.minutes(), session.minutes());
    assertEquals(expectedSession.notes(), session.notes());
    assertEquals(expectedSession.tags(), session.tags());
  }
}
