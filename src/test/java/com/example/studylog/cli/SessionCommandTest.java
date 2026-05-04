package com.example.studylog.cli;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
            StringWriter outString,
            StringWriter errString) {

    }

    private static final int SUCCESS_EXIT_CODE = StudyLogCommandRunnerExitStatus.SUCCESS.code();
    private static final int INVALID_ARGUMENTS_EXIT_CODE = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandWithoutNameArg() {
        String[] args = { "test" };
        SessionCommand sessionCommand = newSessionCommandFixture().sessionCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        SessionCommand sessionCommand = newSessionCommandFixture().sessionCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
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
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentTopicAddArg() {
        String topicName = "test";
        String minutes = "1";
        String notes = "Hello, world";
        String tags = "java,testing";
        String[] args = { "add", topicName, minutes, notes, tags };
        SessionCommandFixture fixture = newSessionCommandFixture();
        SessionCommand sessionCommand = fixture.sessionCommand();

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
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

        fixture.service().addTopic("test");

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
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

        fixture.service().addTopic(topicName);

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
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

        fixture.service().addTopic(topicName);

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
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

        fixture.service().addTopic(topicName);

        assertEquals(INVALID_ARGUMENTS_EXIT_CODE, sessionCommand.parseArgs(args));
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

        fixture.service().addTopic(topicName);

        assertTrue(fixture.service().listSessions().isEmpty());
        assertEquals(SUCCESS_EXIT_CODE, sessionCommand.parseArgs(args));
        assertEquals(1, fixture.service().listSessions().size());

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

    private SessionCommandFixture newSessionCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        StringWriter outString = new StringWriter();
        StringWriter errString = new StringWriter();

        return new SessionCommandFixture(
                service,
                new SessionCommand(
                        service,
                        new PrintWriter(outString, true),
                        new PrintWriter(errString, true)),
                outString,
                errString);
    }
}
