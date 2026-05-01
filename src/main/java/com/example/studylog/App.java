package com.example.studylog;

import com.example.studylog.cli.StudyLogCommandRunner;

public class App {

    private final StudyLogCommandRunner runner = new StudyLogCommandRunner();

    public void main(String[] args) {
        runner.parseArgs(args);
    }
}
