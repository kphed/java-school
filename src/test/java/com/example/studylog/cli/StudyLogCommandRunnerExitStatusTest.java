package com.example.studylog.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class StudyLogCommandRunnerExitStatusTest {

    @Test
    public void successReturnsExpectedCode() {
        assertEquals(0, StudyLogCommandRunnerExitStatus.SUCCESS.code());
    }

    @Test
    public void generalErrorReturnsExpectedCode() {
        assertEquals(1, StudyLogCommandRunnerExitStatus.GENERAL_ERROR.code());
    }

    @Test
    public void invalidArgumentsReturnsExpectedCode() {
        assertEquals(2, StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code());
    }
}
