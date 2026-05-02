package com.example.studylog.cli;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.example.studylog.application.StudyLogService;

public class StudyLogCommandRunner {

    private final StudyLogService service;
    private final TopicCommand topicCommand;
    private final SessionCommand sessionCommand;
    private final SummaryCommand summaryCommand;
    private final List<String> commandUsageTexts;

    public StudyLogCommandRunner(StudyLogService service, TopicCommand topicCommand, SessionCommand sessionCommand, SummaryCommand summaryCommand) {
        this.service = service;
        this.topicCommand = topicCommand;
        this.sessionCommand = sessionCommand;
        this.summaryCommand = summaryCommand;
        this.commandUsageTexts = Stream.of(TopicCommand.COMMAND_USAGE_TEXTS, SessionCommand.COMMAND_USAGE_TEXTS, SummaryCommand.COMMAND_USAGE_TEXTS)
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
            System.out.println(buildUsageText(commandUsageTexts));

            return StudyLogCommandRunnerExitStatus.SUCCESS.code();
        }

        String command = args[0];

        return switch (command) {
            case "topic" ->
                topicCommand.parseArgs(args);
            case "session" ->
                sessionCommand.parseArgs(args);
            case "summary" ->
                summaryCommand.parseArgs(args);
            default ->
                StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        };
    }
}
