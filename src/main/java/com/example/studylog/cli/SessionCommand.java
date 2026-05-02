package com.example.studylog.cli;

import java.util.List;

import com.example.studylog.application.StudyLogService;

public class SessionCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "session add <topic> <minutes> <notes> <tags>",
            "session list");
    private final StudyLogService service;

    public SessionCommand(StudyLogService service) {
        this.service = service;
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            System.out.println(StudyLogCommandRunner.buildUsageText(COMMAND_USAGE_TEXTS));

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        switch (command) {
            case "add": {
            }
            case "list": {
            }
            default: {
                return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        }
    }
}
