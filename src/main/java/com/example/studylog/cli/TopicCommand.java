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

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        return switch (command) {
            case "add" -> {
                if (args.length == 1) {
                    yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
                }

                try {
                    service.addTopic(args[1]);

                    yield StudyLogCommandRunnerExitStatus.SUCCESS.code();
                } catch (IllegalArgumentException exception) {
                    System.out.println(exception.getMessage());

                    yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
                }
            }
            default ->
                StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        };
    }
}
