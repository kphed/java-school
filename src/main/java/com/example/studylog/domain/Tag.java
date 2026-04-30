package com.example.studylog.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

public record Tag(String value) {

    public Tag {
        Objects.requireNonNull(value, "value must not be null");

        value = normalize(value);

        if (value.isBlank()) {
            throw new IllegalArgumentException("value must not be blank");
        }
    }

    private static String normalize(String value) {
        value = Normalizer.normalize(value, Normalizer.Form.NFC);
        value = value.strip();
        value = value.replaceAll("\\s+", " ");
        value = value.toLowerCase(Locale.ROOT);

        return value;
    }
}
