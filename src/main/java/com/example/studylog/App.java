package com.example.studylog;

import java.io.PrintWriter;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.cli.StudyLogCommandRunner;
import com.example.studylog.storage.InMemoryStudyLogRepository;

public class App {

    private final StudyLogCommandRunner runner;

    public App() {
        StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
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
