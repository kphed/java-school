package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class StudyLogCommandRunnerTest {

    @Test
    public void buildUsageTextRejectsNullTexts() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> StudyLogCommandRunner.buildUsageText(null));

        assertEquals("texts must not be null", exception.getMessage());
    }

    @Test
    public void buildUsageTextReturnsEmptyStringForNoTexts() {
        List<String> texts = List.of();
        String expected = "";
        String actual = StudyLogCommandRunner.buildUsageText(texts);

        assertEquals(expected, actual);
    }

    @Test
    public void buildUsageTextJoinsCommandsWithNewlines() {
        String commandUsageText1 = "command1 arg1";
        String commandUsageText2 = "command2 arg1 arg2";
        String commandUsageText3 = "command3 arg1 arg2";
        List<String> texts = List.of(commandUsageText1, commandUsageText2, commandUsageText3);
        String expected = String.join("\n", texts);
        String actual = StudyLogCommandRunner.buildUsageText(texts);

        assertEquals(expected, actual);
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        StudyLogCommandRunner runner = newRunner();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), runner.parseArgs(args));
    }

    private static StudyLogCommandRunner newRunner() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();

        return new StudyLogCommandRunner(
                service,
                new PrintWriter(outStringWriter, true),
                new PrintWriter(errStringWriter, true));
    }
}
