package com.example.studylog.cli;

import java.util.Arrays;
import java.util.List;

final class CommandHelper {
  private CommandHelper() {
  }

  static String buildUsageText(List<String> texts) {
    if (texts == null) {
      throw new IllegalArgumentException("texts must not be null");
    }

    if (texts.isEmpty()) {
      return "";
    }

    return String.join("\n", texts);
  }

  static String[] getCommandArgs(String[] args) {
    return Arrays.copyOfRange(args, 1, args.length);
  }
}
