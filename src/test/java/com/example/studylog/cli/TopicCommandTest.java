package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class TopicCommandTest {

    private static record TopicCommandFixture(
            StudyLogService service,
            TopicCommand topicCommand,
            StringWriter outStringWriter,
            StringWriter errStringWriter) {

    }

    private static final int SUCCESS_EXIT_CODE = StudyLogCommandRunnerExitStatus.SUCCESS.code();
    private static final int INVALID_ARGUMENTS_EXIT_CODE = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();

    @Test
    public void constructorRejectsNullService() {
        StudyLogService invalidService = null;
        PrintWriter out = new PrintWriter(new StringWriter(), true);
        PrintWriter err = new PrintWriter(new StringWriter(), true);
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TopicCommand(invalidService, out, err));
        String expectedExceptionMessage = "service must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorRejectsNullOut() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        PrintWriter invalidOut = null;
        PrintWriter err = new PrintWriter(new StringWriter(), true);
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TopicCommand(service, invalidOut, err));
        String expectedExceptionMessage = "out must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void constructorRejectsNullErr() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        PrintWriter out = new PrintWriter(new StringWriter(), true);
        PrintWriter invalidErr = null;
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TopicCommand(service, out, invalidErr));
        String expectedExceptionMessage = "err must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForEmptyArgs() {
        String[] args = {};
        TopicCommandFixture fixture = newTopicCommandFixture();

        fixture.topicCommand().parseArgs(args);

        assertEquals(CommandHelper.buildUsageText(TopicCommand.COMMAND_USAGE_TEXTS),
                fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandArg() {
        String[] args = { "test" };
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForNonExistentCommandArg() {
        String[] args = { "test" };
        TopicCommandFixture fixture = newTopicCommandFixture();

        fixture.topicCommand().parseArgs(args);

        assertEquals("Command does not exist", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForInvalidNumberOfAddArgs() {
        String[] invalidArgs1 = { "add" };
        String[] invalidArgs2 = { "add", "test1", "test2" };
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, topicCommand.parseArgs(invalidArgs1));
        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, topicCommand.parseArgs(invalidArgs2));
    }

    @Test
    public void parseArgsPrintsErrorMessageForInvalidNumberOfAddArgs() {
        String[] invalidArgs1 = { "add" };
        String[] invalidArgs2 = { "add", "test1", "test2" };
        String[] invalidAddArgs1 = CommandHelper.getCommandArgs(invalidArgs1);
        String[] invalidAddArgs2 = CommandHelper.getCommandArgs(invalidArgs2);
        TopicCommandFixture fixture = newTopicCommandFixture();
        TopicCommand topicCommand = fixture.topicCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Expected %d arguments for 'add' command, received %d";

        topicCommand.parseArgs(invalidArgs1);

        assertEquals(String.format(expectedErrorMessage, TopicCommand.REQUIRED_ADD_ARGS, invalidAddArgs1.length),
                errStringWriter.toString());

        errStringWriter.getBuffer().setLength(0);
        topicCommand.parseArgs(invalidArgs2);

        assertEquals(String.format(expectedErrorMessage, TopicCommand.REQUIRED_ADD_ARGS, invalidAddArgs2.length),
                errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForAddWithNullNameArg() {
        String[] args = { "add", null };
        TopicCommandFixture fixture = newTopicCommandFixture();
        TopicCommand topicCommand = fixture.topicCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForAddWithNullNameArg() {
        String[] args = { "add", null };
        TopicCommandFixture fixture = newTopicCommandFixture();

        fixture.topicCommand().parseArgs(args);

        assertEquals("value must not be null", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForAddWithEmptyNameArg() {
        String[] args = { "add", "" };
        TopicCommandFixture fixture = newTopicCommandFixture();
        TopicCommand topicCommand = fixture.topicCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForAddWithEmptyNameArg() {
        String[] args = { "add", "" };
        TopicCommandFixture fixture = newTopicCommandFixture();

        fixture.topicCommand().parseArgs(args);

        assertEquals("value must not be blank", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForDuplicateTopicName() {
        String nameArg = "name";
        String[] args = { "add", nameArg };
        TopicCommandFixture fixture = newTopicCommandFixture();
        StudyLogService service = fixture.service();

        assertEquals(SUCCESS_EXIT_CODE, fixture.topicCommand().parseArgs(args));
        assertTrue(service.listTopics().stream().anyMatch(topic -> topic.name().value().equals(nameArg)));
        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, fixture.topicCommand().parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForDuplicateTopicName() {
        String nameArg = "name";
        String[] args = { "add", nameArg };
        TopicCommandFixture fixture = newTopicCommandFixture();
        TopicCommand topicCommand = fixture.topicCommand();

        topicCommand.parseArgs(args);
        topicCommand.parseArgs(args);

        assertEquals("topic must not exist", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsSuccessExitCodeForAddWithNameArg() {
        String[] args = { "add", "name" };
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(SUCCESS_EXIT_CODE, topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsSuccessMessageForAddWithNameArg() {
        String topicName = "name";
        String[] args = { "add", topicName };
        TopicCommandFixture fixture = newTopicCommandFixture();
        String expectedSuccessMessage = "Successfully added topic with name %s";

        fixture.topicCommand().parseArgs(args);

        assertEquals(String.format(expectedSuccessMessage, topicName), fixture.outStringWriter().toString());
    }

    @Test
    public void parseArgsStoresNewTopicForAddWithNameArg() {
        String nameArg = "name";
        String[] args = { "add", nameArg };
        TopicCommandFixture fixture = newTopicCommandFixture();
        StudyLogService service = fixture.service();

        assertFalse(service.listTopics().stream().anyMatch(topic -> topic.name().value().equals(nameArg)));

        fixture.topicCommand().parseArgs(args);

        assertTrue(service.listTopics().stream().anyMatch(topic -> topic.name().value().equals(nameArg)));
    }

    private TopicCommandFixture newTopicCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();

        return new TopicCommandFixture(
                service,
                new TopicCommand(
                        service,
                        new PrintWriter(outStringWriter, true),
                        new PrintWriter(errStringWriter, true)),
                outStringWriter,
                errStringWriter);
    }
}
