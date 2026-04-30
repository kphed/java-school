# Day 4: Errors, Boundaries, and CLI Command Routing

## Goal

Turn command-line arguments into service calls with clear success messages, friendly user errors, and useful exit codes.

Today is about boundaries. The CLI is an application boundary. It should translate raw strings into typed service calls and translate exceptions into user-facing output.

## Application Thread

Day 4 turns the domain and service layer into something a user can actually run. The command runner is not throwaway glue; it is the first version of the final app boundary. It should call `StudyLogService`, pass typed values such as minutes and tags, and keep raw `String[] args` out of domain objects.

Every command shape introduced today should either call a real use case now or reserve a deliberate path for a later feature. For example, `summary weekly` may be routed before Day 9 implements reporting, but it should remain the same user-facing command that Day 9 completes.

## What You Should Understand By The End

- The difference between parsing errors, domain errors, and programmer bugs.
- Checked versus unchecked exceptions.
- Why normal user mistakes should not produce stack traces.
- Why parsing belongs outside the domain.
- How exit codes communicate success or failure to the shell.
- How switch expressions can simplify command routing.

## Read These First

- Java tutorial on exceptions: https://docs.oracle.com/javase/tutorial/essential/exceptions/
- `RuntimeException` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/RuntimeException.html
- `IllegalArgumentException` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/IllegalArgumentException.html
- Java language guide for switch expressions: https://docs.oracle.com/en/java/javase/21/language/switch-expressions-and-statements.html
- `Integer.parseInt` docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Integer.html#parseInt(java.lang.String)
- `PrintWriter` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/PrintWriter.html

## Build Target

Support routing for command shapes like:

- `studylog topic add java`
- `studylog session add java 45 "records and constructors" java,basics`
- `studylog session list`
- `studylog session list --topic java`
- `studylog summary weekly`

The commands can call placeholder behavior if the deeper feature is not ready yet, but routing and error handling should be real.

Useful app-layer types may include:

- `StudyLogCommandRunner`, which owns command routing and exit codes.
- Small parsing helpers, if they reduce duplication without hiding command behavior.
- User-facing exception or result types, only where they make CLI error handling clearer.

## Design Constraints

- Command parsing should live in the app layer.
- Domain objects should not parse `String[] args`.
- Services should receive typed values when possible.
- The command runner should return an exit code.
- Normal user mistakes should produce concise messages.
- Unexpected programmer bugs may still fail loudly during development.

## Best Practices

- Keep `main` as a thin shell around an application runner.
- Pass output streams or writers into command code so tests can inspect output.
- Use custom exceptions only when they clarify the boundary.
- Avoid catching `Exception` broadly unless you are at the outermost boundary and have a clear policy.
- Prefer specific validation messages.
- Keep command parsing boring and explicit.

## SOLID Focus

Single Responsibility Principle is the main design pressure today. Command routing should parse user input and call use cases. It should not own domain rules or persistence details.

Open/Closed Principle will become relevant later if command routing grows. For now, avoid a framework-like command system until repeated command structure makes extension painful.

## Hints

- A return code of `0` conventionally means success.
- Non-zero return codes conventionally mean failure.
- Parsing `"45"` into an integer is application-boundary work.
- Deciding that duration must be positive is domain validation.
- A missing command argument is a CLI usage error.
- A missing topic is probably a service/domain error translated into a CLI message.
- You can test command routing without actually launching a separate process.

## Exercises

1. Create a command runner object separate from `main`.
2. Route based on the first command token.
3. Add specific handling for unknown commands.
4. Add specific handling for missing arguments.
5. Parse session duration.
6. Translate invalid duration into a friendly message.
7. Return `0` for successful commands.
8. Return non-zero for user errors.
9. Keep the usage text accessible from invalid command paths.

## Testing Guidance

Test the command runner directly.

Test categories:

- Unknown command returns non-zero.
- Missing command returns non-zero.
- Missing arguments return non-zero.
- Invalid duration returns non-zero.
- Successful topic creation returns zero.
- Successful command prints a useful message.

Avoid launching a full Java subprocess today. That is closer to end-to-end testing and is heavier than needed.

## Common Traps

- Putting parsing logic into domain constructors.
- Printing from service methods.
- Letting user mistakes produce stack traces.
- Catching all exceptions and hiding real bugs.
- Making `main` impossible to test.
- Returning text where a typed result would be clearer.

## Self-Check

Answer these before moving on:

- What is the boundary between CLI parsing and domain validation?
- Which exceptions are expected user mistakes?
- Which exceptions indicate a programmer bug?
- Why return an exit code instead of only printing text?
- Why should tests avoid depending on the real terminal?

## Reflection

Write a short note:

- Which error message would help you as a user?
- Which error should help you as a developer?
- Where did Java's exception model feel different from JavaScript?
