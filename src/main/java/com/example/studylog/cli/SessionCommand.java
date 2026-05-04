package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import com.example.studylog.application.StudyLogService;
import com.example.studylog.domain.StudySession;
import com.example.studylog.domain.TopicName;

public class SessionCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "session add <topic> <minutes> <notes> <tags>",
            "session list");
    public static final int REQUIRED_ADD_ARGS = 4;
    public static final int REQUIRED_LIST_ARGS = 0;
    private final StudyLogService service;
    private final PrintWriter out;
    private final PrintWriter err;

    public SessionCommand(StudyLogService service, PrintWriter out, PrintWriter err) {
        this.service = service;
        this.out = out;
        this.err = err;
    }

    public int parseArgs(String[] args) {
        if (args.length == 0) {
            err.print(StudyLogCommandRunner.buildUsageText(COMMAND_USAGE_TEXTS));

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }

        String command = args[0];

        return switch (command) {
            case "add" -> {
                String[] addArgs = StudyLogCommandRunner.getCommandArgs(args);

                if (addArgs.length != REQUIRED_ADD_ARGS) {
                    err.printf("Expected %d arguments for 'add' command, received %d", REQUIRED_ADD_ARGS,
                            addArgs.length);

                    yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
                }

                yield handleAdd(addArgs);
            }
            case "list" -> {
                String[] listArgs = StudyLogCommandRunner.getCommandArgs(args);

                if (listArgs.length != REQUIRED_LIST_ARGS) {
                    err.printf("Expected %d arguments for 'list' command, received %d", REQUIRED_LIST_ARGS,
                            listArgs.length);

                    yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
                }

                yield handleList();
            }
            default -> {
                err.print("Command does not exist");

                yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        };
    }

    private int handleAdd(String[] args) {
        try {
            TopicName topicName = new TopicName(args[0]);
            int minutes = Integer.parseInt(args[1]);
            String notes = args[2];
            Set<String> tags = Set.of(args[3].split(","));

            service.addSession(topicName, minutes, notes, tags);
            out.print("Successfully added session");

            return StudyLogCommandRunnerExitStatus.SUCCESS.code();
        } catch (NullPointerException | IllegalArgumentException | NoSuchElementException exception) {
            err.printf("Encountered an exception for 'add' command: %s", exception.getMessage());

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }
    }

    private int handleList() {
        List<StudySession> sessions = service.listSessions();
        String output;

        if (sessions.isEmpty()) {
            output = "No sessions found";
        } else {
            output = String.join("\n\n", sessions.stream().map(session -> {
                String sessionOutput = "";
                sessionOutput += "Topic Name: " + session.topic().name().value() + "\n";
                sessionOutput += "Minutes: " + Integer.toString(session.minutes()) + "\n";
                sessionOutput += "Notes: " + session.notes() + "\n";
                sessionOutput += "Tags: " + session.tags();

                return sessionOutput;
            }).toList());
        }

        out.print(output);

        return StudyLogCommandRunnerExitStatus.SUCCESS.code();
    }
}
