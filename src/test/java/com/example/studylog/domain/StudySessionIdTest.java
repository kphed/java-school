package com.example.studylog.domain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class StudySessionIdTest {

    @Test
    public void valueThrowsIfNull() {
        UUID invalidValue = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudySessionId(invalidValue)
        );
        String expectedExceptionMessage = "value must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void valueReturnsValueSetAtConstruction() {
        UUID value = UUID.randomUUID();
        StudySessionId studySessionId = new StudySessionId(value);

        assertEquals(value, studySessionId.value());
    }

}
