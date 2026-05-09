package com.example.studylog;

import java.io.PrintWriter;
import java.nio.file.Path;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.cli.StudyLogCommandRunner;
import com.example.studylog.storage.JsonStudyLogRepository;
import com.example.studylog.storage.StudyLogRepository;

public class App {
    private final StudyLogCommandRunner runner;

    public App() {
        Path topicsFilePath = Path.of("logs", "topics.json");
        Path sessionsFilePath = Path.of("logs", "sessions.json");
        StudyLogRepository repository = new JsonStudyLogRepository(topicsFilePath, sessionsFilePath);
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
