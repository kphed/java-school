package com.example.studylog.cli;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class CommandHelperTest {

  @Test
  public void buildUsageTextRejectsNullTexts() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> CommandHelper.buildUsageText(null));

    assertEquals("texts must not be null", exception.getMessage());
  }

  @Test
  public void buildUsageTextReturnsEmptyStringForNoTexts() {
    List<String> texts = List.of();
    String expected = "";
    String actual = CommandHelper.buildUsageText(texts);

    assertEquals(expected, actual);
  }

  @Test
  public void buildUsageTextJoinsCommandsWithNewlines() {
    String commandUsageText1 = "command1 arg1";
    String commandUsageText2 = "command2 arg1 arg2";
    String commandUsageText3 = "command3 arg1 arg2";
    List<String> texts = List.of(commandUsageText1, commandUsageText2, commandUsageText3);
    String expected = String.join("\n", texts);
    String actual = CommandHelper.buildUsageText(texts);

    assertEquals(expected, actual);
  }

  @Test
  public void getCommandArgsReturnsTailElements() {
    String[] commandArgs = { "command", "arg" };
    String[] expectedArgs = { "arg" };

    assertTrue(Arrays.equals(expectedArgs, CommandHelper.getCommandArgs(commandArgs)));
  }

  @Test
  public void getCommandArgsReturnsEmptyArrayIfInsufficientElements() {
    String[] commandArgs = { "command" };
    String[] expectedArgs = {};

    assertTrue(Arrays.equals(expectedArgs, CommandHelper.getCommandArgs(commandArgs)));
  }
}
