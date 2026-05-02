package com.example.studylog.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class SummaryCommandTest {

    private static record SummaryCommandFixture(
            StudyLogService service, SummaryCommand summaryCommand) {

    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandWithoutNameArg() {
        String[] args = {"test"};
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), summaryCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), summaryCommand.parseArgs(args));
    }

    private SummaryCommandFixture newSummaryCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());

        return new SummaryCommandFixture(service, new SummaryCommand(service));
    }
}
