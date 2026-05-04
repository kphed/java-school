package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.example.studylog.application.StudyLogService;

public class StudyLogCommandRunner {

    private final TopicCommand topicCommand;
    private final SessionCommand sessionCommand;
    private final SummaryCommand summaryCommand;
    private final List<String> commandUsageTexts;
    private final PrintWriter err;

    public StudyLogCommandRunner(StudyLogService service, PrintWriter out, PrintWriter err) {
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

    public static String buildUsageText(List<String> texts) {
        if (texts == null) {
            throw new IllegalArgumentException("texts must not be null");
        }

        if (texts.isEmpty()) {
            return "";
        }

        return String.join("\n", texts);
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            err.print(buildUsageText(commandUsageTexts));

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        return switch (command) {
            case "topic" ->
                topicCommand.parseArgs(getCommandArgs(args));
            case "session" ->
                sessionCommand.parseArgs(getCommandArgs(args));
            case "summary" ->
                summaryCommand.parseArgs(getCommandArgs(args));
            default -> {
                err.print("Command does not exist");

                yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        };
    }

    public List<String> commandUsageTexts() {
        return List.copyOf(commandUsageTexts);
    }

    public static String[] getCommandArgs(String[] args) {
        return Arrays.copyOfRange(args, 1, args.length);
    }
}
