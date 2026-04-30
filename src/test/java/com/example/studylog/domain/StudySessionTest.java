package com.example.studylog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class StudySessionTest {

    private record StudySessionFixture(
            Topic topic,
            int minutes,
            String notes,
            StudySession studySession) {

    }

    private static StudySessionFixture newStudySession() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        StudySession studySession = new StudySession(topic, minutes, notes);

        return new StudySessionFixture(topic, minutes, notes, studySession);
    }

    @Test
    public void constructorThrowsExceptionForNullTopic() {
        Topic invalidTopic = null;
        int minutes = 1;
        String notes = "";
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(invalidTopic, minutes, notes));
        String expectedExceptionMessage = "topic must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorThrowsExceptionForNullNotes() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String invalidNotes = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(topic, minutes, invalidNotes));
        String expectedExceptionMessage = "notes must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -2, -3, -4 })
    public void constructorThrowsExceptionForLessThanOrEqualToZeroMinutes(int invalidMinutes) {
        Topic topic = new Topic("Java");
        String notes = "Java is awesome!";
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new StudySession(topic, invalidMinutes, notes));
        String expectedExceptionMessage = "minutes must be greater than 0";

        assertEquals(expectedExceptionMessage, exception.getMessage());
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
    public void statusDefaultsToPlannedAtConstruction() {
        StudySessionFixture fixture = newStudySession();

        assertEquals(SessionStatus.PLANNED, fixture.studySession.status());
    }

    @Test
    public void markStartedThrowsExceptionIfStatusIsNotPlanned() {
        StudySessionFixture fixture = newStudySession();

        fixture.studySession.markStarted();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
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
                IllegalStateException.class,
                () -> fixture.studySession.markCompleted());
        String expectedExceptionMessage = "status must be started";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void markCompletedThrowsIfStatusIsCompleted() {
        StudySessionFixture fixture = newStudySession();

        fixture.studySession.markStarted();
        fixture.studySession.markCompleted();

        assertEquals(SessionStatus.COMPLETED, fixture.studySession.status());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> fixture.studySession.markCompleted());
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
}
