package com.example.studylog.domain;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class StudySessionTest {

    private static record StudySessionFixture(
            Topic topic, int minutes, String notes, Set<Tag> tags, StudySession studySession) {

    }

    @Test
    public void overloadedConstructorThrowsExceptionForNullId() {
        StudySessionId invalidId = null;
        SessionStatus status = SessionStatus.PLANNED;
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> tags = Set.of(new Tag("language"));
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(invalidId, status, topic, minutes, notes, tags));
        String expectedExceptionMessage = "id must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void overloadedConstructorThrowsExceptionForNullStatus() {
        StudySessionId id = new StudySessionId(UUID.randomUUID());
        SessionStatus invalidStatus = null;
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> tags = Set.of(new Tag("language"));
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(id, invalidStatus, topic, minutes, notes, tags));
        String expectedExceptionMessage = "status must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorThrowsExceptionForNullTopic() {
        Topic invalidTopic = null;
        int minutes = 1;
        String notes = "";
        Set<Tag> tags = Set.of(new Tag("language"));
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(invalidTopic, minutes, notes, tags));
        String expectedExceptionMessage = "topic must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorThrowsExceptionForNullNotes() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String invalidNotes = null;
        Set<Tag> tags = Set.of(new Tag("language"));
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(topic, minutes, invalidNotes, tags));
        String expectedExceptionMessage = "notes must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorThrowsExceptionForNullTags() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> invalidTags = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(topic, minutes, notes, invalidTags));
        String expectedExceptionMessage = "tags must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorThrowsExceptionForEmptyTags() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> invalidTags = Set.of();
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new StudySession(topic, minutes, notes, invalidTags));
        String expectedExceptionMessage = "tags must not be empty";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -2, -3, -4 })
    public void constructorThrowsExceptionForLessThanOrEqualToZeroMinutes(int invalidMinutes) {
        Topic topic = new Topic("Java");
        String notes = "Java is awesome!";
        Set<Tag> tags = Set.of(new Tag("language"));
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new StudySession(topic, invalidMinutes, notes, tags));
        String expectedExceptionMessage = "minutes must be greater than 0";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorThrowsExceptionIfTagsContainsNull() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> tags = new HashSet<>();

        tags.add(null);

        assertThrows(
                NullPointerException.class, () -> new StudySession(topic, minutes, notes, tags));
    }

    @Test
    public void existingStudySessionCanBeRecoveredViaOverloadedConstructor() {
        StudySessionId id = new StudySessionId(UUID.randomUUID());
        SessionStatus status = SessionStatus.STARTED;
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> tags = Set.of(new Tag("language"));
        StudySession studySession = new StudySession(id, status, topic, minutes, notes, tags);

        assertEquals(id, studySession.id());
        assertEquals(status, studySession.status());
        assertEquals(topic, studySession.topic());
        assertEquals(minutes, studySession.minutes());
        assertEquals(notes, studySession.notes());
        assertEquals(tags, studySession.tags());
    }

    @Test
    public void idReturnsValueSetAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertNotNull(fixture.studySession.id());
    }

    @Test
    public void topicReturnsValueSetAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(fixture.topic(), fixture.studySession.topic());
    }

    @Test
    public void minutesReturnsValueSetAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(fixture.minutes(), fixture.studySession.minutes());
    }

    @Test
    public void notesReturnsValueSetAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(fixture.notes(), fixture.studySession.notes());
    }

    @Test
    public void tagsReturnsValueSetAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(fixture.tags(), fixture.studySession.tags());
    }

    @Test
    public void tagsReturnsCopiedValueSetAtConstructionNotReference() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> tags = new HashSet<>(Set.of(new Tag("backend"), new Tag("language")));
        Set<Tag> copyOfTags = Set.copyOf(tags);
        StudySession studySession = new StudySession(topic, minutes, notes, tags);

        assertEquals(tags, studySession.tags());
        assertEquals(copyOfTags, studySession.tags());

        tags.clear();

        assertNotEquals(tags, studySession.tags());
        assertEquals(copyOfTags, studySession.tags());
    }

    @Test
    public void statusDefaultsToPlannedAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(SessionStatus.PLANNED, fixture.studySession.status());
    }

    @Test
    public void markStartedThrowsExceptionIfStatusIsNotPlanned() {
        StudySessionFixture fixture = newStudySession();

        fixture.studySession.markStarted();

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> fixture.studySession.markStarted());
        String expectedExceptionMessage = "status must be planned";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void markStartedChangesStatusFromPlannedToStarted() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(SessionStatus.PLANNED, fixture.studySession.status());

        fixture.studySession.markStarted();

        assertEquals(SessionStatus.STARTED, fixture.studySession.status());
    }

    @Test
    public void markCompletedThrowsExceptionIfStatusIsNotStarted() {
        StudySessionFixture fixture = newStudySession();
        IllegalStateException exception = assertThrows(
                IllegalStateException.class, () -> fixture.studySession.markCompleted());
        String expectedExceptionMessage = "status must be started";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void markCompletedRejectsIfStatusIsCompleted() {
        StudySessionFixture fixture = newStudySession();

        fixture.studySession.markStarted();
        fixture.studySession.markCompleted();

        assertEquals(SessionStatus.COMPLETED, fixture.studySession.status());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class, () -> fixture.studySession.markCompleted());
        String expectedExceptionMessage = "status must be started";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void markCompletedChangesStatusFromStartedToCompleted() {
        StudySessionFixture fixture = newStudySession();

        fixture.studySession.markStarted();

        assertEquals(SessionStatus.STARTED, fixture.studySession.status());

        fixture.studySession.markCompleted();

        assertEquals(SessionStatus.COMPLETED, fixture.studySession.status());
    }

    private static StudySessionFixture newStudySession() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        Set<Tag> tags = Set.of(new Tag("backend"), new Tag("language"));
        StudySession studySession = new StudySession(topic, minutes, notes, tags);

        return new StudySessionFixture(topic, minutes, notes, tags, studySession);
    }
}
