package com.example.studylog;

import java.io.PrintWriter;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.cli.StudyLogCommandRunner;
import com.example.studylog.config.StudyLogModule;
import com.example.studylog.storage.JsonStudyLogRepository;
import com.google.inject.Guice;
import com.google.inject.Injector;

public class App {
    private final StudyLogCommandRunner runner;

    public App() {
        Injector injector = Guice.createInjector(new StudyLogModule());
        JsonStudyLogRepository repository = injector.getInstance(JsonStudyLogRepository.class);
        StudyLogService service = new StudyLogService(repository);
        PrintWriter out = new PrintWriter(System.out, true);
        PrintWriter err = new PrintWriter(System.err, true);
        this.runner = new StudyLogCommandRunner(
                service,
                out,
                err);
    }

    public static void main(String[] args) {
        App app = new App();

        System.exit(app.runner.parseArgs(args));
    }
}
