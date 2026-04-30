package com.example.studylog;

import java.util.List;

public class App {

    private static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "topic add <name>",
            "session add <topic> <minutes> <notes> <tags>",
            "session list",
            "summary weekly");

    public static void main(String[] args) {
        System.out.println(buildUsageText(COMMAND_USAGE_TEXTS));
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
}
