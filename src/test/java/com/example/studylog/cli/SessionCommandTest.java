package com.example.studylog.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class SessionCommandTest {

    private static record SessionCommandFixture(
            StudyLogService service, SessionCommand sessionCommand) {

    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandWithoutNameArg() {
        String[] args = {"test"};
        SessionCommand sessionCommand = newSessionCommandFixture().sessionCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), sessionCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        SessionCommand sessionCommand = newSessionCommandFixture().sessionCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), sessionCommand.parseArgs(args));
    }

    private SessionCommandFixture newSessionCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());

        return new SessionCommandFixture(service, new SessionCommand(service));
    }
}
