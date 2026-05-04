package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class SummaryCommandTest {

    private static record SummaryCommandFixture(
            StudyLogService service,
            SummaryCommand summaryCommand,
            StringWriter outStringWriter,
            StringWriter errStringWriter) {

    }

    private static final int SUCCESS_EXIT_CODE = StudyLogCommandRunnerExitStatus.SUCCESS.code();
    private static final int INVALID_ARGUMENTS_EXIT_CODE = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandWithoutNameArg() {
        String[] args = { "test" };
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, summaryCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, summaryCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsSuccessExitCodeForValidWeeklyArgs() {
        String[] args = { "weekly" };
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(SUCCESS_EXIT_CODE, summaryCommand.parseArgs(args));
    }

    private SummaryCommandFixture newSummaryCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();

        return new SummaryCommandFixture(
                service,
                new SummaryCommand(
                        service,
                        new PrintWriter(outStringWriter, true),
                        new PrintWriter(errStringWriter, true)),
                outStringWriter,
                errStringWriter);
    }
}
