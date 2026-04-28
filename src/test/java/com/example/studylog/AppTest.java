package com.example.studylog;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class AppTest {

    @Test
    public void buildUsageTextRejectsNullTexts() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> App.buildUsageText(null)
        );

        assertEquals("texts must not be null", exception.getMessage());
    }

    @Test
    public void buildUsageTextReturnsEmptyStringForNoTexts() {
        List<String> texts = List.of();
        String expected = "";
        String actual = App.buildUsageText(texts);

        assertEquals(expected, actual);
    }

    @Test
    public void buildUsageTextJoinsCommandsWithNewlines() {
        String commandUsageText1 = "command1 arg1";
        String commandUsageText2 = "command2 arg1 arg2";
        String commandUsageText3 = "command3 arg1 arg2";
        List<String> texts = List.of(commandUsageText1, commandUsageText2, commandUsageText3);
        String expected = String.join("\n", texts);
        String actual = App.buildUsageText(texts);

        assertEquals(expected, actual);
    }
}
