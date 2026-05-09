package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.config.annotations.StderrPrintWriter;
import com.example.studylog.config.annotations.StdoutPrintWriter;
import com.google.inject.Inject;

public class StudyLogCommandRunner {

    private final TopicCommand topicCommand;
    private final SessionCommand sessionCommand;
    private final SummaryCommand summaryCommand;
    private final List<String> commandUsageTexts;
    private final PrintWriter err;

    @Inject
    public StudyLogCommandRunner(StudyLogService service, @StdoutPrintWriter PrintWriter out,
            @StderrPrintWriter PrintWriter err) {
        Objects.requireNonNull(service, "service must not be null");
        Objects.requireNonNull(out, "out must not be null");
        Objects.requireNonNull(err, "err must not be null");

        this.err = err;
        this.topicCommand = new TopicCommand(service, out, err);
        this.sessionCommand = new SessionCommand(service, out, err);
        this.summaryCommand = new SummaryCommand(out, err);
        this.commandUsageTexts = Stream
                .of(TopicCommand.COMMAND_USAGE_TEXTS, SessionCommand.COMMAND_USAGE_TEXTS,
                        SummaryCommand.COMMAND_USAGE_TEXTS)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            err.printf(CommandHelper.buildUsageText(commandUsageTexts));

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        return switch (command) {
            case "topic" ->
                topicCommand.parseArgs(CommandHelper.getCommandArgs(args));
            case "session" ->
                sessionCommand.parseArgs(CommandHelper.getCommandArgs(args));
            case "summary" ->
                summaryCommand.parseArgs(CommandHelper.getCommandArgs(args));
            default -> {
                err.printf("Command does not exist");

                yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        };
    }

    public List<String> commandUsageTexts() {
        return List.copyOf(commandUsageTexts);
    }
}
