package com.example.studylog.cli;

public enum StudyLogCommandRunnerExitStatus {
    SUCCESS(0),
    GENERAL_ERROR(1),
    INVALID_ARGUMENTS(2);

    private final int code;

    StudyLogCommandRunnerExitStatus(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }
}
