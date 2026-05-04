package com.example.studylog.cli;

import java.io.PrintWriter;
import java.util.List;

import com.example.studylog.application.StudyLogService;

public class TopicCommand {

    public static final List<String> COMMAND_USAGE_TEXTS = List.of(
            "topic add <name>");
    public static final int REQUIRED_ADD_ARGS = 1;
    private final StudyLogService service;
    private final PrintWriter out;
    private final PrintWriter err;

    public TopicCommand(StudyLogService service, PrintWriter out, PrintWriter err) {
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
            default -> {
                err.print("Command does not exist");

                yield StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
            }
        };
    }

    private int handleAdd(String[] args) {
        try {
            String name = args[0];

            service.addTopic(name);
            out.printf("Successfully added topic with name %s", name);

            return StudyLogCommandRunnerExitStatus.SUCCESS.code();
        } catch (NullPointerException | IllegalArgumentException exception) {
            err.print(exception.getMessage());

            return StudyLogCommandRunnerExitStatus.INVALID_ARGUMENTS.code();
        }
    }
}
