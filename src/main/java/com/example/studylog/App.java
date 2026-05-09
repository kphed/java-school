package com.example.studylog;

import com.example.studylog.cli.StudyLogCommandRunner;
import com.example.studylog.config.StudyLogModule;
import com.google.inject.Guice;
import com.google.inject.Injector;

public class App {
    private final StudyLogCommandRunner runner;

    public App() {
        Injector injector = Guice.createInjector(new StudyLogModule());
        this.runner = injector.getInstance(StudyLogCommandRunner.class);
    }

    public static void main(String[] args) {
        App app = new App();

        System.exit(app.runner.parseArgs(args));
    }
}
