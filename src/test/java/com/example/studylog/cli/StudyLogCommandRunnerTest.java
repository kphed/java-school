package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class StudyLogCommandRunnerTest {
    private static record StudyLogCommandRunnerFixture(
            StudyLogCommandRunner runner,
            StringWriter outStringWriter,
            StringWriter errStringWriter) {

    }

    private static final int INVALID_ARGUMENTS_EXIT_CODE = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();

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
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();

        return new StudyLogCommandRunnerFixture(
                new StudyLogCommandRunner(
                        service,
                        new PrintWriter(outStringWriter, true),
                        new PrintWriter(errStringWriter, true)),
                outStringWriter,
                errStringWriter);
    }
}
