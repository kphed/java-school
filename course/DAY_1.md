# Day 1: Project Setup and Java Mental Model

## Goal

Create the initial Maven project and a tiny CLI entry point that prints a help message. Today is about building the feedback loop: edit, compile, test, run.

Do not optimize the application design yet. A simple working project is the win.

## Application Thread

Day 1 creates the runnable shell for the final StudyLog app. The usage text is not placeholder trivia; it is the first statement of the user workflows the rest of the course will implement.

The early `App` class should stay small because later days will move real behavior into domain, service, storage, and CLI routing classes. Today, the app only needs enough structure to compile, run, test, and communicate the intended commands.

## What You Should Understand By The End

- What the JDK provides.
- What Maven provides.
- Why Java source files live under `src/main/java`.
- How package names map to directories.
- What `public static void main(String[] args)` is doing.
- How command-line arguments reach a Java program.
- How to run tests from Maven.

## Read These First

Short on time? Read the focused Day 1 guide first: [Day 1 Guide](../guides/DAY_1.md).

- Maven Getting Started Guide: https://maven.apache.org/guides/getting-started/index.html
- Maven Quickstart Archetype: https://maven.apache.org/archetypes/maven-archetype-quickstart/
- Java 21 documentation home: https://docs.oracle.com/en/java/javase/21/
- Java command-line arguments tutorial: https://docs.oracle.com/javase/tutorial/essential/environment/cmdLineArgs.html
- `System` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html
- `PrintStream` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/PrintStream.html
- JUnit 5 User Guide: https://docs.junit.org/current/user-guide/

For the "print usage text" exercise, the relevant Java API is `System.out`, whose type is `PrintStream`. The method family to inspect is `print`, `println`, and `printf`.

## Build Target

The app should run and show usage text for these future commands:

- `topic add <name>`
- `session add <topic> <minutes> <notes>`
- `session list`
- `summary weekly`

You do not need to implement these commands today. You are only making the app communicate what commands will exist later.

Purpose check for today's artifacts:

- `App` is the JVM entry point for the final CLI app.
- Usage text names the commands later days will make real.
- The first test exists to prove the Maven/JUnit feedback loop works before domain logic arrives.
- `pom.xml` is the build contract the rest of the course will extend deliberately.

## Suggested Work Sequence

1. Verify your Java and Maven versions.
2. Confirm Maven is using Java 21.
3. Inspect `pom.xml`.
4. Inspect the generated `App.java`.
5. Rename packages only if you intentionally want a different namespace.
6. Replace the starter output with StudyLog usage text.
7. Run the application from Maven or your IDE.
8. Run the test suite.
9. Package the app.

## Commands To Practice

Use these as workflow commands, not as magic incantations:

- `java -version`
- `mvn -version`
- `mvn test`
- `mvn package`
- `mvn exec:java` if you add the Maven Exec Plugin later

If `mvn test` and VS Code disagree, trust `mvn test` first. The terminal build is the source of truth.

## Best Practices

- Keep `main` tiny. It is an entry point, not a home for business logic.
- Do not parse all command behavior today. Usage text is enough.
- Keep package names lowercase.
- Keep class names in `UpperCamelCase`.
- Keep method and variable names in `lowerCamelCase`.
- Do not add libraries until you know what problem they solve.
- Prefer one small test that proves the build works over no tests.

## SOLID Focus

Single Responsibility Principle starts today. `main` has one job: adapt JVM startup into your application. It should not become the place where command parsing, formatting, persistence, and business rules accumulate.

For Day 1, the practical move is to keep usage text generation separate from process startup. That gives you normal code to test while leaving `main` as a thin adapter.

## Hints

- The `args` parameter contains command-line tokens after the class name or JAR name.
- Usage text can be assembled directly for now. You do not need a CLI library.
- If output formatting feels annoying, that is normal. Later, a CLI library such as Picocli can help, but it would hide too much on day 1.
- If Maven cannot find your test framework, inspect the dependencies in `pom.xml`.
- If Java cannot find your class, compare the package declaration with the folder path.

## Exercises

1. Explain the directory path `src/main/java/com/example/studylog/App.java`.
2. Explain what package `com.example.studylog` means.
3. Make the app print StudyLog usage text.
4. Run the app manually.
5. Add or keep one minimal test that proves JUnit runs.
6. Run `mvn test`.
7. Run `mvn package`.

## Testing Guidance

Today, do not overthink testing. You are proving the test runner works.

Good first test goals:

- A tiny pure method returns a known string.
- Or the starter test passes and you can explain why.

Avoid testing terminal output directly today unless you are curious. Capturing stdout is useful later, but it adds ceremony before you understand the basics.

## Self-Check

Answer these before moving on:

- What is the difference between the JDK and Maven?
- What does Maven put under `target/`?
- Why does Java care about package names?
- What is the fully qualified name of `App`?
- What happens when you run `mvn test`?
- What happens when you run `mvn package`?

## Reflection

Write a short note:

- What felt familiar from JavaScript or TypeScript?
- What felt stricter?
- Which compiler or Maven error did you see, and how did you read it?
