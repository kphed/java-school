package com.example.studylog.cli;

import java.util.List;

public class StudyLogCommandRunner {

    private static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "topic add <name>",
            "session add <topic> <minutes> <notes> <tags>",
            "session list",
            "summary weekly");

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
            System.out.println(buildUsageText(COMMAND_USAGE_TEXTS));
        }

        return 0;
    }
}
