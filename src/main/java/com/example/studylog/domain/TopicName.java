package com.example.studylog.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

public record TopicName(String value) {

    public TopicName {
        Objects.requireNonNull(value, "value must not be null");

        value = normalize(value);

        if (value.isBlank()) {
            throw new IllegalArgumentException("value must not be blank");
        }
    }

    public String lookupKey() {
        return value.toLowerCase(Locale.ROOT);
    }

    private static String normalize(String value) {
        value = Normalizer.normalize(value, Normalizer.Form.NFC);
        value = value.strip();
        value = value.replaceAll("\\s+", " ");

        return value;
    }
}
