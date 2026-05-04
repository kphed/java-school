package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.List;

import com.example.studylog.application.StudyLogService;

public class SummaryCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "summary weekly");
    private final StudyLogService service;
    private final PrintWriter out;
    private final PrintWriter err;

    public SummaryCommand(StudyLogService service, PrintWriter out, PrintWriter err) {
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
            case "weekly" -> {
                System.out.println("Weekly summary is not available yet");

                yield StudyLogCommandRunnerExitStatus.SUCCESS.code();
            }
            default ->
                StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        };
    }

}
