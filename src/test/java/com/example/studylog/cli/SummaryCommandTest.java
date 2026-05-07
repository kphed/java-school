package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class SummaryCommandTest {

    private static record SummaryCommandFixture(
            SummaryCommand summaryCommand,
            StringWriter outStringWriter,
            StringWriter errStringWriter) {

    }

    private static final int SUCCESS_EXIT_CODE = StudyLogCommandRunnerExitStatus.SUCCESS.code();
    private static final int INVALID_ARGUMENTS_EXIT_CODE = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();

    @Test
    public void constructorRejectsNullOut() {
        PrintWriter invalidOut = null;
        PrintWriter err = new PrintWriter(new StringWriter(), true);
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SummaryCommand(invalidOut, err));
        String expectedExceptionMessage = "out must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorRejectsNullErr() {
        PrintWriter out = new PrintWriter(new StringWriter(), true);
        PrintWriter invalidErr = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SummaryCommand(out, invalidErr));
        String expectedExceptionMessage = "err must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandArg() {
        String[] args = { "test" };
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, summaryCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForNonExistentCommandArg() {
        String[] args = { "test" };
        SummaryCommandFixture fixture = newSummaryCommandFixture();

        fixture.summaryCommand().parseArgs(args);

        assertEquals("Command does not exist", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, summaryCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForEmptyArgs() {
        String[] args = {};
        SummaryCommandFixture fixture = newSummaryCommandFixture();

        fixture.summaryCommand().parseArgs(args);

        assertEquals(CommandHelper.buildUsageText(SummaryCommand.COMMAND_USAGE_TEXTS),
                fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsSuccessExitCodeForValidWeeklyArgs() {
        String[] args = { "weekly" };
        SummaryCommand summaryCommand = newSummaryCommandFixture().summaryCommand();

        assertEquals(SUCCESS_EXIT_CODE, summaryCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsSuccessMessageForValidWeeklyArgs() {
        String[] args = { "weekly" };
        SummaryCommandFixture fixture = newSummaryCommandFixture();

        fixture.summaryCommand().parseArgs(args);

        assertEquals("Weekly summary is not available yet", fixture.outStringWriter().toString());
    }

    private SummaryCommandFixture newSummaryCommandFixture() {
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();

        return new SummaryCommandFixture(
                new SummaryCommand(
                        new PrintWriter(outStringWriter, true),
                        new PrintWriter(errStringWriter, true)),
                outStringWriter,
                errStringWriter);
    }
}
