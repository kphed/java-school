package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.Tag;
import com.example.studylog.domain.TopicName;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class SessionCommandTest {

    private static record SessionCommandFixture(
            StudyLogService service,
            SessionCommand sessionCommand,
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
                () -> new SessionCommand(invalidService, out, err));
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
                () -> new SessionCommand(service, invalidOut, err));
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
                () -> new SessionCommand(service, out, invalidErr));
        String expectedExceptionMessage = "err must not be null";

        assertEquals(expectedExceptionMessage, exception.getMessage());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandArg() {
        String[] args = { "test" };
        SessionCommandFixture fixture = newSessionCommandFixture();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, fixture.sessionCommand().parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForNonExistentCommandArg() {
        String[] args = { "test" };
        SessionCommandFixture fixture = newSessionCommandFixture();

        fixture.sessionCommand().parseArgs(args);

        assertEquals("Command does not exist", fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        SessionCommand sessionCommand = newSessionCommandFixture().sessionCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsErrorMessageForEmptyArgs() {
        String[] args = {};
        SessionCommandFixture fixture = newSessionCommandFixture();

        fixture.sessionCommand().parseArgs(args);

        assertEquals(CommandHelper.buildUsageText(SessionCommand.COMMAND_USAGE_TEXTS),
                fixture.errStringWriter().toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForInsufficientAddArg() {
        String[] invalidArgs1 = { "add", "test1" };
        String[] invalidArgs2 = { "add", "test1", "test2" };
        String[] invalidArgs3 = { "add", "test1", "test2", "test3" };
        SessionCommand sessionCommand = newSessionCommandFixture().sessionCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(invalidArgs1));
        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(invalidArgs2));
        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(invalidArgs3));
    }

    @Test
    public void parseArgsPrintsErrorMessageForInvalidNumberOfAddArgs() {
        String[] invalidArgs1 = { "add", "test1" };
        String[] invalidAddArgs1 = CommandHelper.getCommandArgs(invalidArgs1);
        String[] invalidArgs2 = { "add", "test1", "test2" };
        String[] invalidAddArgs2 = CommandHelper.getCommandArgs(invalidArgs2);
        String[] invalidArgs3 = { "add", "test1", "test2", "test3" };
        String[] invalidAddArgs3 = CommandHelper.getCommandArgs(invalidArgs3);
        String[] invalidArgs4 = { "add", "test1", "test2", "test3", "test4", "test5" };
        String[] invalidAddArgs4 = CommandHelper.getCommandArgs(invalidArgs4);
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Expected %d arguments for 'add' command, received %d";

        sessionCommand.parseArgs(invalidArgs1);

        assertEquals(String.format(expectedErrorMessage, SessionCommand.REQUIRED_ADD_ARGS, invalidAddArgs1.length),
                errStringWriter.toString());

        clearStringWriterBuffer(errStringWriter);
        sessionCommand.parseArgs(invalidArgs2);

        assertEquals(String.format(expectedErrorMessage, SessionCommand.REQUIRED_ADD_ARGS, invalidAddArgs2.length),
                errStringWriter.toString());

        clearStringWriterBuffer(errStringWriter);
        sessionCommand.parseArgs(invalidArgs3);

        assertEquals(String.format(expectedErrorMessage, SessionCommand.REQUIRED_ADD_ARGS, invalidAddArgs3.length),
                errStringWriter.toString());

        clearStringWriterBuffer(errStringWriter);
        sessionCommand.parseArgs(invalidArgs4);

        assertEquals(String.format(expectedErrorMessage, SessionCommand.REQUIRED_ADD_ARGS, invalidAddArgs4.length),
                errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentTopicAddArg() {
        String topicName = "test";
        String minutes = "1";
        String notes = "Hello, world";
        String tags = "java,testing";
        String[] args = { "add", topicName, minutes, notes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Encountered an exception for 'add' command: %s";

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(String.format(expectedErrorMessage, "topic must exist for topicName"), errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForInvalidTopicNameAddArg() {
        String invalidTopicName = null;
        String invalidMinutes = "1";
        String notes = "Hello, world";
        String tags = "java,testing";
        String[] args = { "add", invalidTopicName, invalidMinutes, notes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Encountered an exception for 'add' command: %s";

        fixture.service().addTopic("test");

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(String.format(expectedErrorMessage, "value must not be null"), errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForInvalidMinutesAddArg() {
        String topicName = "test";
        String minutes = "0";
        String notes = "Hello, world";
        String tags = "java,testing";
        String[] args = { "add", topicName, minutes, notes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Encountered an exception for 'add' command: %s";

        fixture.service().addTopic(topicName);

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(String.format(expectedErrorMessage, "minutes must be greater than 0"), errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForInvalidNotesAddArg() {
        String topicName = "test";
        String minutes = "1";
        String invalidNotes = null;
        String tags = "java,testing";
        String[] args = { "add", topicName, minutes, invalidNotes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Encountered an exception for 'add' command: %s";

        fixture.service().addTopic(topicName);

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(String.format(expectedErrorMessage, "notes must not be null"), errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForInvalidTagsAddArg() {
        String topicName = "test";
        String minutes = "1";
        String notes = "Hello, world";
        String invalidTags = ",";
        String[] args = { "add", topicName, minutes, notes, invalidTags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter errStringWriter = fixture.errStringWriter();
        String expectedErrorMessage = "Encountered an exception for 'add' command: %s";

        fixture.service().addTopic(topicName);

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(String.format(expectedErrorMessage, "tags must not be empty"), errStringWriter.toString());
    }

    @Test
    public void parseArgsReturnsSuccessExitCodeForValidAddArgs() {
        String topicName = "test";
        String minutes = "1";
        String notes = "Hello, world";
        String tags = "java,testing";
        String[] args = { "add", topicName, minutes, notes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter out = fixture.outStringWriter();
        String expectedSuccessMessage = "Successfully added session";

        fixture.service().addTopic(topicName);

        assertTrue(fixture.service().listSessions().isEmpty());
        assertEquals(SUCCESS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(1, fixture.service().listSessions().size());
        assertEquals(expectedSuccessMessage, out.toString());

        TopicName topicNameRecord = new TopicName(topicName);
        StudySession session = fixture.service().listSessionsForTopic(topicNameRecord).getFirst();
        Set<Tag> tagsSet = Arrays.stream(tags.split(",")).map(Tag::new).collect(Collectors.toSet());

        assertEquals(topicNameRecord, session.topic().name());
        assertEquals(Integer.parseInt(minutes), session.minutes());
        assertEquals(notes, session.notes());
        assertEquals(tagsSet, session.tags());
    }

    @Test
    public void parseArgsReturnsSuccessExitCodeForValidListArgs() {
        String topicName = "test";
        int minutes = 1;
        String notes = "Hello, world";
        Set<String> tags = Set.of("java", "testing");
        String[] args = { "list" };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();

        assertEquals(SUCCESS_EXIT_CODE, sessionCommand.parseArgs(args));

        fixture.service().addTopic(topicName);
        fixture.service().addSession(new TopicName(topicName), minutes, notes, tags);

        assertEquals(SUCCESS_EXIT_CODE, sessionCommand.parseArgs(args));
    }

    @Test
    public void parseArgsPrintsSuccessMessageForValidAddArgs() {
        String topicName = "test";
        String minutes = "1";
        String notes = "Hello, world";
        String tags = "java,testing";
        String[] args = { "add", topicName, minutes, notes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();
        StringWriter out = fixture.outStringWriter();
        String expectedSuccessMessage = "Successfully added session";

        fixture.service().addTopic(topicName);
        sessionCommand.parseArgs(args);

        assertEquals(expectedSuccessMessage, out.toString());
    }

    private SessionCommandFixture newSessionCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        StringWriter outStringWriter = new StringWriter();
        StringWriter errStringWriter = new StringWriter();

        return new SessionCommandFixture(
                service,
                new SessionCommand(
                        service,
                        new PrintWriter(outStringWriter, true),
                        new PrintWriter(errStringWriter, true)),
                outStringWriter,
                errStringWriter);
    }

    private void clearStringWriterBuffer(StringWriter writer) {
        writer.getBuffer().setLength(0);
    }
}
