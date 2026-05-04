package com.example.studylog.cli;

import java.util.List;

import com.example.studylog.application.StudyLogService;

public class SummaryCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "summary weekly");
    private final StudyLogService service;

    public SummaryCommand(StudyLogService service) {
        this.service = service;
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            System.out.println(StudyLogCommandRunner.buildUsageText(COMMAND_USAGE_TEXTS));

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        return switch (command) {
            case "weekly" -> {
                System.out.println("Weekly summary is not available yet");

                yield StudyLogCommandRunnerExitStatus.SUCCESS.code();
            }
            default ->
                StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        };
    }

}
