# Day 4 Guide: Errors, Boundaries, and CLI Command Routing

This guide is the fast path for Day 4. Day 3 gave you an application core: a service, a repository boundary, and in-memory state. Day 4 gives that core a command-line boundary.

The key mental shift:

```text
The CLI is not the domain.
The CLI translates raw strings into application calls.
The CLI translates application results and errors into user-facing output.
```

Today you are not building JSON persistence, Guice wiring, summaries, or a polished command framework. You are building a small, testable command runner that can sit between `main` and `StudyLogService`.

## Day 4 Goal

Create command routing that can handle shapes like:

```text
studylog topic add java
studylog session add java 45 "records and constructors" java,basics
studylog session list
studylog session list --topic java
studylog summary weekly
```

The command runner should:

```text
parse command tokens
call StudyLogService
print useful success messages
print friendly user errors
return meaningful exit codes
```

Suggested new type:

```text
StudyLogCommandRunner
```

Each type should have a purpose in the final app:

```text
App                    thin executable entry point
StudyLogCommandRunner  CLI command routing and user-facing error handling
StudyLogService        application use cases
StudyLogRepository     storage boundary
```

The command runner matters because later days add JSON persistence, reporting, and Guice. Those should plug into the same user-facing command shape rather than forcing the app to relearn how commands work.

## Suggested Package Layout

Keep your domain, application, and storage packages:

```text
src/main/java/com/example/studylog/domain
src/main/java/com/example/studylog/application
src/main/java/com/example/studylog/storage
```

Add a CLI package:

```text
src/main/java/com/example/studylog/cli
```

One reasonable layout:

```text
src/main/java/com/example/studylog/App.java
src/main/java/com/example/studylog/cli/StudyLogCommandRunner.java
src/test/java/com/example/studylog/cli/StudyLogCommandRunnerTest.java
```

Dependency direction should stay simple:

```text
domain       depends on nothing app-specific
application  depends on domain and repository boundary
storage      depends on domain and implements repository boundary
cli          depends on application
App          wires the app and calls cli
```

The domain package should not import CLI classes. The service should not print to the terminal. `App` should not contain a large command parser.

## What A CLI Boundary Does

A boundary converts between the outside world and your app's internal model.

For a command-line app, the outside world is:

```text
String[] args
stdout
stderr
process exit codes
```

Your internal model is:

```text
TopicName
int minutes
Set<String> raw tags
StudyLogService method calls
exceptions from application/domain rules
```

So the command runner owns questions like:

```text
Which command did the user type?
Are enough arguments present?
Can "45" be parsed as an integer?
Should output go to stdout or stderr?
Which exit code should be returned?
```

It should not own questions like:

```text
Can a topic name be blank?
Can minutes be zero?
Does the topic already exist?
How are tags normalized?
How are sessions stored?
```

Those rules already belong to the domain, service, or repository.

## Keep `main` Thin

`main` is hard to test directly because it is tied to process startup.

Prefer this shape:

```text
App.main creates dependencies
App.main creates StudyLogCommandRunner
App.main calls runner.run(args)
App.main exits with the returned code
```

The testable behavior should live in:

```text
StudyLogCommandRunner
```

not in:

```text
public static void main(String[] args)
```

This is the Java equivalent of keeping a Node.js `bin` file thin and putting real behavior in importable modules.

## Exit Codes

Shell commands communicate success or failure with integer exit codes.

Common convention:

```text
0     success
non-0 failure
```

For this course, keep it simple:

```text
0     command succeeded
1     user error or command failure
```

You do not need a complex exit-code enum today. If named constants make the code clearer, use small constants:

```text
SUCCESS = 0
ERROR = 1
```

The important habit is that command code returns a code instead of only printing text.

## Output Streams

Avoid hard-coding `System.out.println(...)` inside command logic.

Why?

```text
Tests need to inspect output.
Success output and error output are different channels.
Printing directly makes command behavior harder to verify.
```

Prefer passing output collaborators into the runner:

```text
PrintWriter out
PrintWriter err
```

Then tests can use in-memory writers, while `App.main` can use the real console.

The split should usually be:

```text
stdout  successful command output
stderr  user-facing errors and usage messages
```

This mirrors how real CLI tools behave.

## Parsing Versus Validation

Day 4 is partly about learning where errors belong.

Parsing belongs at the CLI boundary:

```text
"45" -> 45
"java,basics" -> Set<String>
String[] args -> command choice
```

Domain validation belongs in domain types:

```text
TopicName rejects blank names.
Tag rejects blank values.
StudySession rejects non-positive minutes.
```

Service validation belongs in service use cases:

```text
duplicate topic names are rejected.
sessions cannot be created for missing topics.
```

The CLI should not duplicate every domain rule. It should catch expected exceptions and turn them into useful user messages.

## Error Categories

Use this mental model:

```text
Parsing error       user typed an invalid command shape
Domain error        user supplied invalid domain data
Service error       user requested an invalid use case
Programmer bug      code is broken or assumptions are wrong
```

Examples:

```text
Missing command argument        parsing error
"abc" for minutes               parsing error
blank topic name                domain error
duplicate topic                 service error
NullPointerException in code    programmer bug
```

Normal user mistakes should not print stack traces.

Programmer bugs can fail loudly while you are learning. Do not hide every exception behind a generic message too early.

## Checked Versus Unchecked Exceptions

Java has checked and unchecked exceptions.

Unchecked exceptions extend:

```text
RuntimeException
```

Examples you are already using:

```text
IllegalArgumentException
NullPointerException
NoSuchElementException
```

Checked exceptions must be declared or caught. You will see more of them on Day 5 when file I/O arrives.

For Day 4, most user mistakes can be represented with unchecked exceptions or direct command-runner error returns. Do not introduce checked exceptions just to make command parsing feel official.

## Friendly Errors

A friendly CLI error should be short and actionable.

Good:

```text
Missing topic name.
Usage: studylog topic add <name>
```

Good:

```text
Minutes must be a whole number.
Usage: studylog session add <topic> <minutes> <notes> <tags>
```

Less helpful:

```text
java.lang.ArrayIndexOutOfBoundsException
```

Less helpful:

```text
Something went wrong.
```

The user should know what to fix.

## Command Shapes

Start with explicit command shapes. Avoid building a command framework on Day 4.

Reasonable command groups:

```text
topic
session
summary
help
```

Reasonable subcommands:

```text
topic add
session add
session list
session list --topic
summary weekly
```

Some commands may call placeholder output for future behavior. For example, if weekly summaries are a Day 9 feature, Day 4 can route `summary weekly` and print a clear "not implemented yet" style message. Keep the command path stable if it appears in the final app.

## Switch Expressions

Java switch expressions are useful for routing small command sets.

Conceptually:

```java
return switch (command) {
    case "topic" -> runTopicCommand(args);
    case "session" -> runSessionCommand(args);
    case "summary" -> runSummaryCommand(args);
    default -> unknownCommand(command);
};
```

This is often clearer than a long chain of:

```java
if (...) {
} else if (...) {
} else if (...) {
}
```

Do not force everything into one giant switch. It is fine for the top-level router to delegate to small private methods.

## Argument Checks

Command parsing should check argument counts before indexing into arrays.

Risky:

```java
String topicName = args[2];
```

if the user typed:

```text
studylog topic add
```

Safer habit:

```text
Before reading args[index], make sure args.length is large enough.
```

The exact helper is up to you. A tiny private method can be useful if several command paths need the same argument-count check.

## Parsing Integers

Use:

```java
Integer.parseInt(value)
```

It throws:

```text
NumberFormatException
```

when the string is not a valid integer.

The command runner can catch that and print a user-facing message:

```text
Minutes must be a whole number.
```

Let `StudySession` still enforce:

```text
minutes must be positive
```

That way, the CLI handles string parsing, and the domain handles domain validity.

## Parsing Tags

A simple Day 4 tag format is:

```text
java,basics,records
```

The CLI can split that into raw strings:

```text
Set<String>
```

Then `StudyLogService` can convert raw strings into `Tag` values, as Day 3 established.

Be careful with empty tag input:

```text
java,
```

or:

```text
,
```

You do not need a perfect parser today. Decide the behavior and make it visible in a small test if it matters for your command shape.

## Usage Text

Usage text should be easy to reach from invalid command paths.

Examples:

```text
Usage:
  studylog topic add <name>
  studylog session add <topic> <minutes> <notes> <tags>
  studylog session list
  studylog session list --topic <topic>
```

Avoid scattering many slightly different usage strings throughout the runner. A private method or constant is enough.

Do not over-design this into a help system yet.

## Testing Strategy

Test the command runner directly.

Good test shape:

```text
create real StudyLogService with InMemoryStudyLogRepository
create in-memory output writers
call runner.run(args)
assert exit code
assert output text
assert service state if needed
```

Avoid launching a full Java subprocess today. That belongs closer to end-to-end testing and is heavier than Day 4 needs.

Test categories:

```text
missing command returns non-zero
unknown command returns non-zero
missing arguments return non-zero
invalid duration returns non-zero
successful topic creation returns zero
successful topic creation prints useful output
successful session creation returns zero
session list prints stored sessions
session list by topic filters output
```

You do not need every possible invalid command on the first pass. Cover the important paths and keep the feedback loop short.

## Suggested TDD Sequence

Use small steps.

### Step 1: Create The Runner

Write a test:

```text
missing command returns non-zero
```

Then create:

```text
StudyLogCommandRunner
```

with a method shaped like:

```text
run(String[] args)
```

It should return an exit code.

### Step 2: Unknown Commands

Write:

```text
unknown command returns non-zero and prints usage
```

This gives you the top-level router.

### Step 3: Topic Add

Write:

```text
topic add creates a topic and returns zero
```

This connects the CLI to `StudyLogService.addTopic`.

Add a test for missing topic name:

```text
topic add without a name returns non-zero
```

### Step 4: Session Add

Write:

```text
session add creates a session for an existing topic
```

This teaches CLI-to-service conversion:

```text
String topic name
String minutes -> int minutes
String tags -> Set<String>
```

Then test invalid duration:

```text
session add with non-numeric minutes returns non-zero
```

### Step 5: Session List

Write:

```text
session list prints stored sessions
session list --topic prints only matching sessions
```

Keep formatting simple. You can improve display later.

### Step 6: Main Delegation

Once the runner is tested, make `App.main` delegate to it.

This step should be small because the behavior already lives in the runner.

## Common Design Questions

### Should The Runner Use An Interface?

Probably not today.

`StudyLogCommandRunner` is a concrete application boundary. You can test it directly. An interface would not buy much until you have multiple command runner implementations, which is unlikely.

### Should Commands Be Classes?

Not yet.

Start with explicit routing methods. If command behavior grows and you see repeated structure, command classes may become useful later.

Day 4 is about learning boundaries and errors, not inventing a command framework.

### Should The Service Print Messages?

No.

The service should return domain/application results or throw meaningful exceptions. The CLI decides how to present those results to a user.

This keeps the service reusable for later boundaries:

```text
CLI
JSON-backed app
tests
maybe HTTP someday
```

### Should The CLI Catch Every Exception?

No.

Catch expected user-facing failures:

```text
IllegalArgumentException
NoSuchElementException
NumberFormatException
```

when you know how to translate them into helpful messages.

Avoid this inside normal command code:

```java
catch (Exception exception)
```

Broad catches can hide programmer bugs. If you add an outermost catch later, make the policy deliberate.

## What Not To Build Today

Do not build:

```text
JSON persistence
Guice modules
advanced command framework
reflection-based routing
annotation-based commands
interactive prompts
colored terminal output
shell completion
full subprocess end-to-end tests
```

Day 4 is already teaching enough:

```text
boundaries
argument parsing
exceptions
exit codes
stdout and stderr
testable command routing
```

Keep the scope tight.

## Day 4 Definition Of Done

You are done when:

```text
StudyLogCommandRunner exists.
main is thin or ready to become thin.
The runner calls StudyLogService for real use cases.
The runner returns 0 for successful commands.
The runner returns non-zero for user errors.
Missing or unknown commands produce friendly output.
Invalid duration produces friendly output.
Normal user mistakes do not produce stack traces.
Command runner tests inspect exit codes and output.
Domain and service classes do not know about CLI parsing.
```

You should be able to explain:

```text
why String[] args should not enter domain objects
why services should not print to the terminal
why tests should call the runner instead of launching a process
why exit codes matter
which errors are parsing errors
which errors are domain or service errors
```

## Self-Check Questions

Before moving to Day 5, answer these:

```text
Which class owns command routing?
Which class owns parsing minutes?
Which class owns validating positive minutes?
Which class owns duplicate topic detection?
Where should usage text be printed?
What should happen when a user types an unknown command?
What should happen when the code has a programmer bug?
```

If the answer to any domain rule is "the command runner," revisit the boundary. The runner should translate user input, not become the place where business rules live.

## Reflection

Write a short note:

```text
Which error was easiest to test?
Which error message would help you as a user?
Where did Java exceptions feel different from JavaScript errors?
What made the command runner testable?
What did you choose not to build today?
```

Day 4 turns your application core into something a user can touch. Keep the CLI boring, explicit, and testable. That is what makes later persistence and Guice work feel like wiring instead of a rewrite.
