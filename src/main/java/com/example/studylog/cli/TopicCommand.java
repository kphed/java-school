package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.List;

import com.example.studylog.application.StudyLogService;

public class TopicCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "topic add <name>");
    private final StudyLogService service;
    private final PrintWriter out;
    private final PrintWriter err;

    public TopicCommand(StudyLogService service, PrintWriter out, PrintWriter err) {
        this.service = service;
        this.out = out;
        this.err = err;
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
