package com.example.studylog;

import java.util.List;

public class App {

    // Usage text for app commands.
    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "topic add <name>",
            "session add <topic> <minutes> <notes>",
            "session list",
            "summary weekly"
    );

    public static void main(String[] args) {
        System.out.println(buildUsageText(COMMAND_USAGE_TEXTS));
    }

    public static String buildUsageText(List<String> texts) {
        if (texts == null) {
            throw new IllegalArgumentException("texts must not be null");
        }

        // Return an empty string if `texts` is empty.
        if (texts.isEmpty()) {
            return "";
        }

        String output = "";

        for (String text : texts) {
            // Build usage text string.
            output += text + "\n";
        }

        return output;
    }
}
