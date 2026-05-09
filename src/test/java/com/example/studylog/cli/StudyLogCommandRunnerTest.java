package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class StudyLogCommandRunnerTest {
    private static record StudyLogCommandRunnerFixture(
            StudyLogCommandRunner runner,
            PrintWriter out,
            PrintWriter err,
            StringWriter outStringWriter,
            StringWriter errStringWriter,
            TopicCommand topicCommand,
            SessionCommand sessionCommand,
            SummaryCommand summaryCommand) {

    }

    private static final int INVALID_ARGUMENTS_EXIT_CODE = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();

    @Test
    public void constructorRejectsNullErr() {
        StudyLogCommandRunnerFixture fixture = newStudyLogCommandRunnerFixture();
        PrintWriter invalidErr = null;
        TopicCommand topicCommand = fixture.topicCommand();
        SessionCommand sessionCommand = fixture.sessionCommand();
        SummaryCommand summaryCommand = fixture.summaryCommand();
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudyLogCommandRunner(invalidErr, topicCommand, sessionCommand, summaryCommand));
        String expectedExceptionMessage = "err must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorRejectsNullTopicCommand() {
        StudyLogCommandRunnerFixture fixture = newStudyLogCommandRunnerFixture();
        PrintWriter err = fixture.err();
        TopicCommand invalidTopicCommand = null;
        SessionCommand sessionCommand = fixture.sessionCommand();
        SummaryCommand summaryCommand = fixture.summaryCommand();
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudyLogCommandRunner(err, invalidTopicCommand, sessionCommand, summaryCommand));
        String expectedExceptionMessage = "topicCommand must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorRejectsNullSessionCommand() {
        StudyLogCommandRunnerFixture fixture = newStudyLogCommandRunnerFixture();
        PrintWriter err = fixture.err();
        TopicCommand topicCommand = fixture.topicCommand();
        SessionCommand invalidSessionCommand = null;
        SummaryCommand summaryCommand = fixture.summaryCommand();
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudyLogCommandRunner(err, topicCommand, invalidSessionCommand, summaryCommand));
        String expectedExceptionMessage = "sessionCommand must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorRejectsNullSummaryCommand() {
        StudyLogCommandRunnerFixture fixture = newStudyLogCommandRunnerFixture();
        PrintWriter err = fixture.err();
        TopicCommand topicCommand = fixture.topicCommand();
        SessionCommand sessionCommand = fixture.sessionCommand();
        SummaryCommand invalidSummaryCommand = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new StudyLogCommandRunner(err, topicCommand, sessionCommand, invalidSummaryCommand));
        String expectedExceptionMessage = "summaryCommand must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandArg() {
        String[] args = { "test" };
        StudyLogCommandRunner runner = newStudyLogCommandRunnerFixture().runner();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, runner.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForNonExistentCommandArg() {
        String[] args = { "test" };
        StudyLogCommandRunnerFixture fixture = newStudyLogCommandRunnerFixture();

        fixture.runner().parseArgs(args);

        assertEquals("Command does not exist", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        StudyLogCommandRunner runner = newStudyLogCommandRunnerFixture().runner();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, runner.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForEmptyArgs() {
        String[] args = {};
        StudyLogCommandRunnerFixture fixture = newStudyLogCommandRunnerFixture();
        StudyLogCommandRunner runner = fixture.runner();

        runner.parseArgs(args);

        assertEquals(CommandHelper.buildUsageText(runner.commandUsageTexts()),
                fixture.errStringWriter().toString());
    }

    private static StudyLogCommandRunnerFixture newStudyLogCommandRunnerFixture() {
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();
        PrintWriter out = new PrintWriter(outStringWriter, true);
        PrintWriter err = new PrintWriter(errStringWriter, true);
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        TopicCommand topicCommand = new TopicCommand(service, out, err);
        SessionCommand sessionCommand = new SessionCommand(service, out, err);
        SummaryCommand summaryCommand = new SummaryCommand(out, err);

        return new StudyLogCommandRunnerFixture(
                new StudyLogCommandRunner(
                        err,
                        topicCommand,
                        sessionCommand,
                        summaryCommand),
                out,
                err,
                outStringWriter,
                errStringWriter,
                topicCommand,
                sessionCommand,
                summaryCommand);
    }
}
