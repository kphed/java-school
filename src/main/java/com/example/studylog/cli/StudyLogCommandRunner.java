package com.example.studylog.cli;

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

    public StudyLogCommandRunner(StudyLogService service) {
        this.topicCommand = new TopicCommand(service);
        this.sessionCommand = new SessionCommand(service);
        this.summaryCommand = new SummaryCommand(service);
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
        int exitCode;
        boolean hasCommandArgs = args.length > 1;

        switch (command) {
            case "topic" -> {
                if (hasCommandArgs) {
                    exitCode = topicCommand.parseArgs(getCommandArgs(args));
                } else {
                    System.out.println(StudyLogCommandRunner.buildUsageText(TopicCommand.COMMAND_USAGE_TEXTS));

                    exitCode = StudyLogCommandRunnerExitStatus.SUCCESS.code();
                }
            }
            case "session" -> {
                if (hasCommandArgs) {
                    exitCode = sessionCommand.parseArgs(getCommandArgs(args));
                } else {
                    System.out.println(StudyLogCommandRunner.buildUsageText(SessionCommand.COMMAND_USAGE_TEXTS));

                    exitCode = StudyLogCommandRunnerExitStatus.SUCCESS.code();
                }
            }
            case "summary" -> {
                if (hasCommandArgs) {
                    exitCode = summaryCommand.parseArgs(getCommandArgs(args));
                } else {
                    System.out.println(StudyLogCommandRunner.buildUsageText(SummaryCommand.COMMAND_USAGE_TEXTS));

                    exitCode = StudyLogCommandRunnerExitStatus.SUCCESS.code();
                }
            }
            default -> {
                exitCode = StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        }

        return exitCode;
    }

    private static String[] getCommandArgs(String[] args) {
        return Arrays.copyOfRange(args, 1, args.length);
    }
}
