package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.List;
import java.util.Objects;

import com.example.studylog.config.annotations.StderrPrintWriter;
import com.example.studylog.config.annotations.StdoutPrintWriter;
import com.google.inject.Inject;

public class SummaryCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "summary weekly");
    public static final int REQUIRED_WEEKLY_ARGS = 0;
    private final PrintWriter out;
    private final PrintWriter err;

    @Inject
    public SummaryCommand(@StdoutPrintWriter PrintWriter out,
            @StderrPrintWriter PrintWriter err) {
        Objects.requireNonNull(out, "out must not be null");
        Objects.requireNonNull(err, "err must not be null");

        this.out = out;
        this.err = err;
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            err.printf(CommandHelper.buildUsageText(COMMAND_USAGE_TEXTS));

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        return switch (command) {
            case "weekly" -> {
                String[] weeklyArgs = CommandHelper.getCommandArgs(args);

                if (weeklyArgs.length != REQUIRED_WEEKLY_ARGS) {
                    err.printf("Expected %d arguments for 'weekly' command, received %d", REQUIRED_WEEKLY_ARGS,
                            weeklyArgs.length);

                    yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
                }

                out.printf("Weekly summary is not available yet");

                yield StudyLogCommandRunnerExitStatus.SUCCESS.code();
            }
            default -> {
                err.printf("Command does not exist");

                yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        };
    }

}
