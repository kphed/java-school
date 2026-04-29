package com.example.studylog.domain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class StudySessionIdTest {

    @Test
    public void valueIsNotNull() {
        StudySessionId studySessionId = new StudySessionId(UUID.randomUUID());

        assertNotEquals(studySessionId, null);
    }

    @Test
    public void valueThrowsIfNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySessionId(null)
        );

        assertEquals("value must not be null", exception.getMessage());
    }
}
