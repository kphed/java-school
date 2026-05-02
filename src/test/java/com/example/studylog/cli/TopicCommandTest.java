package com.example.studylog.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class TopicCommandTest {

    @Test
    public void parseArgsReturnsSuccessExitCodeForEmptyArgs() {
        String[] args = {};
        TopicCommand runner = newTopicCommand();

        assertEquals(StudyLogCommandRunnerExitStatus.SUCCESS.code(), runner.parseArgs(args));
    }

    private TopicCommand newTopicCommand() {
        return new TopicCommand(new StudyLogService(new InMemoryStudyLogRepository()));
    }
}
