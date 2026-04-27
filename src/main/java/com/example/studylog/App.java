package com.example.studylog;

public class App {

    // Usage text for app commands.
    public static final String[] COMMAND_USAGE_TEXTS = {
        "topic add <name>",
        "session add <topic> <minutes> <notes>",
        "session list",
        "summary weekly"
    };

    public static void main(String[] args) {
        System.out.println(buildUsageText(COMMAND_USAGE_TEXTS));
    }

    public static String buildUsageText(String[] texts) {
        if (texts == null) {
            throw new IllegalArgumentException("texts must not be null");
        }

        // Return an empty string if `texts` is empty.
        if (texts.length == 0) {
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
