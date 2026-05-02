package com.example.studylog.cli;

import java.util.List;

import com.example.studylog.application.StudyLogService;

public class TopicCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "topic add <name>");
    private final StudyLogService service;

    public TopicCommand(StudyLogService service) {
        this.service = service;
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            System.out.println(StudyLogCommandRunner.buildUsageText(COMMAND_USAGE_TEXTS));

            return StudyLogCommandRunnerExitStatus.SUCCESS.code();
        }

        String command = args[0];

        switch (command) {
            case "add": {
            }
            default: {
                return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        }
    }
}
