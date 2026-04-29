package com.example.studylog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class StudySessionTest {

    @Test
    public void constructorThrowsExceptionForNullTopic() {
        Topic invalidTopic = null;
        int minutes = 1;
        String notes = "";
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySession(invalidTopic, minutes, notes)
        );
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
                () -> new StudySession(topic, minutes, invalidNotes)
        );
        String expectedExceptionMessage = "notes must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -2, -3, -4})
    public void constructorThrowsExceptionForLessThanOrEqualToZeroMinutes(int invalidMinutes) {
        Topic topic = new Topic("Java");
        String notes = "Java is awesome!";
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new StudySession(topic, invalidMinutes, notes)
        );
        String expectedExceptionMessage = "minutes must be greater than 0";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void topicReturnsValueSetAtConstruction() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        StudySession studySession = new StudySession(topic, minutes, notes);

        assertEquals(topic, studySession.topic());
    }

    @Test
    public void minutesReturnsValueSetAtConstruction() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        StudySession studySession = new StudySession(topic, minutes, notes);

        assertEquals(minutes, studySession.minutes());
    }

    @Test
    public void notesReturnsValueSetAtConstruction() {
        Topic topic = new Topic("Java");
        int minutes = 1;
        String notes = "Java is awesome!";
        StudySession studySession = new StudySession(topic, minutes, notes);

        assertEquals(notes, studySession.notes());
    }
}
