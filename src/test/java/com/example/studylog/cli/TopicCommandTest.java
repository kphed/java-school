package com.example.studylog.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class TopicCommandTest {

    private static record TopicCommandFixture(
            StudyLogService service, TopicCommand topicCommand) {

    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForEmptyArgs() {
        String[] args = {};
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForNonExistentCommandWithoutNameArg() {
        String[] args = {"test"};
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForAddCommandWithoutNameArg() {
        String[] args = {"add"};
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsSuccessExitCodeForAddCommandWithNameArg() {
        String[] args = {"add", "name"};
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.SUCCESS.code(), topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForAddCommandWithEmptyNameArg() {
        String[] args = {"add", ""};
        TopicCommand topicCommand = newTopicCommandFixture().topicCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), topicCommand.parseArgs(args));
    }

    @Test
    public void parseArgsReturnsInvalidArgumentsExitCodeForDuplicateTopicName() {
        String nameArg = "name";
        String[] args = {"add", nameArg};
        TopicCommandFixture fixture = newTopicCommandFixture();
        StudyLogService service = fixture.service();
        int exitCode = fixture.topicCommand().parseArgs(args);

        assertEquals(StudyLogCommandRunnerExitStatus.SUCCESS.code(), exitCode);
        assertTrue(service.listTopics().stream().anyMatch(topic -> topic.name().value().equals(nameArg)));
        assertEquals(StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code(), fixture.topicCommand().parseArgs(args));
    }

    @Test
    public void parseArgsStoresNewTopicForAddCommandWithNameArg() {
        String nameArg = "name";
        String[] args = {"add", nameArg};
        TopicCommandFixture fixture = newTopicCommandFixture();
        StudyLogService service = fixture.service();

        assertFalse(service.listTopics().stream().anyMatch(topic -> topic.name().value().equals(nameArg)));

        fixture.topicCommand().parseArgs(args);

        assertTrue(service.listTopics().stream().anyMatch(topic -> topic.name().value().equals(nameArg)));
    }

    private TopicCommandFixture newTopicCommandFixture() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());

        return new TopicCommandFixture(service, new TopicCommand(service));
    }
}
