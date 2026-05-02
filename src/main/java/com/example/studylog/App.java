package com.example.studylog;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.cli.StudyLogCommandRunner;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class App {

    private final StudyLogCommandRunner runner;

    public App() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
        this.runner = new StudyLogCommandRunner(
                service
        );
    }

    public static void main(String[] args) {
        App app = new App();

        app.runner.parseArgs(args);
    }
}
