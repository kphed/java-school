# Java School

This repository is a hands-on Java course for a senior JavaScript developer who is new to Java. The goal is not to memorize Java syntax. The goal is to build enough real software, with enough feedback from tests and refactoring, that idiomatic Java starts to feel natural.

You will build one application over 1-2 weeks:

StudyLog: a command-line study tracker.

The app will let you:

- Create learning topics.
- Add study sessions to a topic.
- Record duration, notes, tags, and completion status.
- List and search sessions.
- Generate weekly summaries.
- Persist data.
- Test core behavior thoroughly.
- Refactor toward clean, idiomatic Java.
- Add dependency injection with Google Guice at the point where it clarifies the design.

This is intentionally not a web app. A CLI keeps the focus on Java itself: types, collections, exceptions, testing, file I/O, persistence boundaries, object design, packages, build tools, and dependency injection. After this course, Spring Boot or other server frameworks will make more sense because you will understand the Java beneath them.

## Expected Background

You are assumed to be a strong JavaScript or TypeScript developer. That means you already understand:

- Functions, modules, objects, arrays, maps, sets.
- Async thinking, though this course does not emphasize concurrency until the end.
- Testing concepts.
- Dependency management.
- Refactoring.
- API boundaries.

You are not assumed to know:

- Java syntax.
- The Java type system.
- JVM project structure.
- Maven or Gradle.
- JUnit.
- Java idioms around null, exceptions, equality, immutability, streams, records, and packages.

## Learning Outcomes

By the end, you should be able to:

- Read and write vanilla Java confidently.
- Model a small domain with records, classes, enums, interfaces, and collections.
- Use Maven to build, test, and package an application.
- Write fast unit tests with JUnit 5 and AssertJ.
- Use Mockito selectively without turning tests into implementation snapshots.
- Understand when to prefer plain constructors, factories, interfaces, records, or dependency injection.
- Use Jackson for JSON serialization.
- Use SLF4J and Logback for logging.
- Understand Java exception strategy: checked exceptions, unchecked exceptions, wrapping, and boundary translation.
- Apply Java naming, package, and formatting conventions.
- Understand enough Google Guice to use it in small or legacy Java services.
- Apply SOLID object-oriented design principles in a practical Java codebase.
- Know what to postpone: advanced concurrency, annotation processors, reflection-heavy frameworks, custom classloaders, complex generics, and enterprise framework internals.

## Recommended Tooling

Install these before starting:

- Java 21 LTS.
- Maven 3.9+.
- Git.
- IntelliJ IDEA Community or Ultimate.

Useful commands:

```text
java --version
mvn --version
```

Prefer Java 21 for this course. It gives you modern Java features such as records, switch expressions, improved collections APIs, and strong long-term support.

## Application Architecture

The app grows in layers:

```text
studylog
  app        command-line entry point and command routing
  domain     core business objects and rules
  service    use cases such as adding sessions and generating summaries
  storage    persistence interfaces and implementations
  config     dependency wiring
```

The dependency direction should stay simple:

```text
app -> service -> domain
app -> storage
service -> storage interface
storage -> domain
config -> everything it wires
```

The domain should not know about the CLI, files, JSON, logging, or Guice.

## Libraries Used

Core libraries:

- JUnit 5: standard modern Java testing framework.
- AssertJ: fluent assertions that read clearly.
- Mockito: mocking library, used sparingly at service boundaries.
- Jackson: JSON serialization and deserialization.
- SLF4J plus Logback: logging facade plus implementation.
- Google Guice: lightweight dependency injection.

Optional later libraries:

- Picocli for production-grade CLI parsing.
- jqwik for property-based testing.
- Spotless for formatting.
- Error Prone for static analysis.
- Testcontainers when you move to database-backed services.

Do not add all optional libraries immediately. Java projects become hard to learn when every concept is hidden behind a framework. Add tools when the pain is real and the lesson is clear.

## Should You Learn Guice Now?

Yes, but only lightly.

Guice is worth learning now because it teaches dependency injection without the size and conventions of Spring. You will see how constructor injection works, how interfaces are bound to implementations, and how object graphs are assembled.

Do not start with Guice on day one. First write plain Java constructors by hand. Once the app has services, storage, and a CLI, Guice will solve an actual problem: wiring dependencies without scattering construction logic everywhere.

What to learn now:

- Constructor injection.
- Interfaces as boundaries.
- Guice modules.
- Binding interfaces to implementations.
- Requesting an application entry object from an injector.

What to postpone:

- Scopes beyond singleton.
- Assisted injection.
- Private modules.
- Multibindings.
- Provider-heavy designs.
- Mixing Guice with large frameworks.

Rule of thumb: Guice should make object creation clearer. If it makes the code harder to follow, remove it and use constructors.

## SOLID Principles In This Course

SOLID is a set of object-oriented design principles. In this course, use SOLID as a review lens, not as a reason to add abstractions early.

- Single Responsibility Principle: a class should have one clear reason to change.
- Open/Closed Principle: behavior should be extendable without rewriting stable code, when extension is a real need.
- Liskov Substitution Principle: implementations of an interface should be usable anywhere the interface is expected.
- Interface Segregation Principle: callers should not depend on methods they do not use.
- Dependency Inversion Principle: high-level policy should depend on abstractions at meaningful boundaries, not low-level details.

StudyLog will practice SOLID gradually:

- Day 1 keeps `main` as a thin entry point.
- Day 2 puts domain rules in domain types.
- Day 3 introduces repository boundaries only where storage is a real axis of change.
- Day 4 separates CLI parsing from business behavior.
- Day 5 keeps JSON and file I/O out of the domain.
- Day 6 uses dependency injection without letting Guice leak into business code.
- Day 7 tests behavior instead of implementation details.
- Day 8 explicitly reviews class responsibilities and abstractions.
- Day 9 treats time as a dependency.
- Day 10 reviews the whole design for practical SOLID adherence.

The main warning: SOLID does not mean "make everything an interface." Good Java design starts simple, then introduces abstractions when responsibilities and boundaries are clear.

## Course Format

Each day has:

- Build goal.
- Java concepts.
- SOLID design focus.
- Libraries or tools.
- Exercises.
- Tests.
- Definition of done.
- Reflection questions.

Do not skip the reflection questions. They are where a senior JavaScript developer turns existing engineering instincts into Java-specific judgment.

## 10-Day Course

Detailed daily guides live in `course/`:

- [Day 1: Project Setup and Java Mental Model](course/DAY_1.md)
- [Day 2: Domain Modeling With Records, Classes, Enums, and Validation](course/DAY_2.md)
- [Day 3: Collections, Generics, and Service Methods](course/DAY_3.md)
- [Day 4: Errors, Boundaries, and CLI Command Routing](course/DAY_4.md)
- [Day 5: File Persistence With Jackson](course/DAY_5.md)
- [Day 6: Dependency Injection With Constructors, Then Guice](course/DAY_6.md)
- [Day 7: Testing Methodology and Test Design](course/DAY_7.md)
- [Day 8: Idiomatic Java Refactoring](course/DAY_8.md)
- [Day 9: Reporting, Dates, and Time](course/DAY_9.md)
- [Day 10: Packaging, Review, and Next Steps](course/DAY_10.md)

### Day 1: Project Setup and Java Mental Model

Build goal:

Create the initial Maven project and a tiny CLI entry point that prints a help message.

Concepts:

- JVM, JDK, JRE, bytecode.
- Maven project structure.
- Packages versus JavaScript modules.
- `public static void main(String[] args)`.
- Classes, methods, visibility, and static members.
- Java naming conventions.
- Compilation as a stricter feedback loop than JavaScript.

Tools:

- Java 21.
- Maven.
- IntelliJ.

Suggested project structure:

```text
src/main/java/com/example/studylog/App.java
src/test/java/com/example/studylog/AppTest.java
pom.xml
```

Exercises:

- Create a Maven project.
- Add a main class.
- Print usage text for commands:
  - `topic add <name>`
  - `session add <topic> <minutes> <notes>`
  - `session list`
  - `summary weekly`
- Run the app from Maven.

Tests:

- Add one simple JUnit 5 test that proves the test runner works.

Definition of done:

- `mvn test` passes.
- `mvn package` produces a build artifact.
- You can explain the difference between source code, compiled classes, and a packaged artifact.

Reflection:

- What does Java force you to state explicitly that JavaScript usually infers at runtime?
- Which parts feel like TypeScript, and which parts do not?

### Day 2: Domain Modeling with Records, Classes, Enums, and Validation

Build goal:

Model the core StudyLog domain.

Concepts:

- Records for immutable data carriers.
- Classes for behavior and lifecycle.
- Enums for closed sets of values.
- Constructors and compact constructors.
- Value equality versus identity equality.
- `equals`, `hashCode`, and `toString`.
- Null handling and validation.
- `Optional` as a return type, not a field default.

Domain objects:

- `TopicId`
- `Topic`
- `StudySessionId`
- `StudySession`
- `SessionStatus`
- `Tag`

Suggested rules:

- Topic names cannot be blank.
- Study session duration must be positive.
- Notes may be empty but not null.
- Tags are normalized to lowercase.
- A session belongs to exactly one topic.

Exercises:

- Implement the domain objects.
- Use records where the data is immutable and behavior is small.
- Use an enum for session status.
- Add validation in constructors.
- Compare two records with the same values and observe equality.

Tests:

- Test valid construction.
- Test invalid names.
- Test invalid duration.
- Test tag normalization.
- Test value equality.

Definition of done:

- Domain tests pass.
- Invalid domain states cannot be created through public constructors.
- You can explain when a Java record is a good fit.

Reflection:

- In JavaScript, invalid states are often prevented by convention or runtime checks. How does Java let you move some of that protection closer to object creation?
- When would a mutable class be clearer than a record?

### Day 3: Collections, Generics, and Service Methods

Build goal:

Create an in-memory service that can add topics, add sessions, list sessions, and filter sessions by topic.

Concepts:

- `List`, `Map`, `Set`.
- Interfaces versus implementations: `List` versus `ArrayList`.
- Generics.
- Iteration with loops.
- Streams where they improve readability.
- Defensive copying.
- Immutability boundaries.
- Package-private helpers.

Service types:

- `StudyLogService`
- `InMemoryStudyLogRepository`
- `StudyLogRepository`

Suggested service methods:

```text
Topic addTopic(String name)
StudySession addSession(String topicName, int minutes, String notes, Set<String> tags)
List<StudySession> listSessions()
List<StudySession> listSessionsForTopic(String topicName)
```

Exercises:

- Store topics by normalized name.
- Store sessions by ID.
- Return immutable copies from public methods.
- Decide what happens when a session is added for a missing topic.

Tests:

- Adding a topic stores it.
- Adding a duplicate topic fails clearly.
- Adding a session to an existing topic works.
- Adding a session to a missing topic fails clearly.
- Returned lists cannot mutate internal state.

Definition of done:

- You have a small use-case service with tests.
- You can explain why method signatures use collection interfaces.
- You have used at least one stream and at least one normal loop, and can explain which was clearer in each case.

Reflection:

- How do Java generics compare with TypeScript generics?
- Where did Java's explicit types make the code easier or harder to change?

### Day 4: Errors, Boundaries, and CLI Command Routing

Build goal:

Turn command-line arguments into service calls with clear error messages.

Concepts:

- Checked versus unchecked exceptions.
- Custom exceptions.
- Boundary translation.
- Separating parsing from business logic.
- Returning exit codes.
- `switch` expressions.
- Input validation at the edge versus in the domain.

CLI behavior:

```text
studylog topic add java
studylog session add java 45 "records and constructors" java,basics
studylog session list
studylog session list --topic java
studylog summary weekly
```

Exercises:

- Write a command router.
- Keep parsing code outside the domain.
- Return exit code `0` for success.
- Return non-zero exit codes for user errors.
- Print friendly messages for invalid commands.

Tests:

- Test command parsing without invoking the real terminal.
- Test unknown command.
- Test missing arguments.
- Test invalid duration.
- Test successful command calls the service.

Definition of done:

- CLI routing is tested without relying on manual terminal testing.
- Domain exceptions do not leak as stack traces for normal user mistakes.
- You can explain why parsing belongs at the application boundary.

Reflection:

- Which errors are programmer bugs?
- Which errors are expected user mistakes?
- Should both be represented the same way?

### Day 5: File Persistence with Jackson

Build goal:

Persist topics and sessions to a JSON file.

Concepts:

- Interfaces as storage boundaries.
- Serialization and deserialization.
- DTOs versus domain objects.
- `Path`, `Files`, and basic file I/O.
- Handling missing files.
- Translating I/O exceptions.
- Stable file formats.

Library:

- Jackson.

Storage behavior:

- On startup, load existing data if the file exists.
- If the file does not exist, start with empty data.
- After a write operation, save data.
- Keep domain validation active when loading.

Exercises:

- Add a JSON-backed repository.
- Decide whether to serialize domain objects directly or use DTOs.
- Prefer DTOs if direct serialization starts shaping your domain awkwardly.
- Handle corrupt JSON with a clear application-level error.

Tests:

- Loading from a missing file starts empty.
- Saving and reloading preserves topics and sessions.
- Corrupt JSON fails clearly.
- Invalid saved data does not bypass domain validation.

Definition of done:

- Data survives between app runs.
- Persistence tests use temporary directories.
- The domain package does not import Jackson.

Reflection:

- Why should persistence details not influence core domain design too early?
- What would change if this storage were SQLite or Postgres instead of JSON?

### Day 6: Dependency Injection with Constructors, Then Guice

Build goal:

Clean up object creation and introduce Google Guice.

Concepts:

- Dependency injection as a design technique.
- Constructor injection.
- Composition root.
- Manual wiring before framework wiring.
- Guice modules.
- Binding interfaces to implementations.
- Avoiding service locator style.

Library:

- Google Guice.

Exercises:

- First wire the app manually in `main`.
- Identify where object creation is becoming repetitive.
- Add a `StudyLogModule`.
- Bind `StudyLogRepository` to the JSON-backed implementation.
- Ask Guice for the top-level application runner.
- Keep constructors explicit and testable.

Tests:

- Service tests should still instantiate dependencies directly.
- Add a small wiring test only if useful.
- Do not mock Guice.

Definition of done:

- The app runs with Guice wiring.
- Business classes do not call `Injector` directly.
- You can remove Guice and still understand the object graph.

Reflection:

- What problem did Guice solve here?
- What new complexity did it introduce?
- Where would constructor injection alone have been enough?

### Day 7: Testing Methodology and Test Design

Build goal:

Improve the test suite so it describes behavior, not implementation details.

Concepts:

- Test pyramid.
- Unit tests versus integration tests.
- State-based testing.
- Interaction testing.
- Test fixtures.
- Temporary directories.
- Parameterized tests.
- Edge cases.
- Avoiding overspecified mocks.

Libraries:

- JUnit 5.
- AssertJ.
- Mockito.

Exercises:

- Review every test name.
- Prefer names that describe behavior.
- Replace unnecessary mocks with real objects.
- Add parameterized tests for invalid inputs.
- Add integration tests for CLI plus JSON repository.
- Add one Mockito test only where interaction matters.

Testing guidelines:

- Domain tests should be fast and pure.
- Service tests should use in-memory repositories unless persistence matters.
- Persistence tests should use temporary files.
- CLI tests should capture output and exit codes.
- Mockito is useful at boundaries, not as a default.

Definition of done:

- Tests fail for meaningful regressions.
- Tests are readable as documentation.
- `mvn test` is fast enough to run constantly.

Reflection:

- Which tests gave you confidence?
- Which tests felt brittle?
- Did any mock assert implementation instead of behavior?

### Day 8: Idiomatic Java Refactoring

Build goal:

Refactor the app for clarity, small methods, better names, and better boundaries.

Concepts:

- Tell, do not ask.
- Law of Demeter as a practical guideline.
- Cohesion.
- Avoiding anemic service methods when domain behavior belongs in the domain.
- Records versus classes revisited.
- Static helpers versus instance collaborators.
- Package organization.
- Sealed classes as an optional modeling tool.
- Formatting and import hygiene.

Exercises:

- Find duplicated validation.
- Move behavior closer to the data it protects.
- Replace unclear booleans with enums or clear methods.
- Shorten long methods.
- Review public API surface.
- Make classes package-private unless they need to be public.
- Remove comments that explain obvious code.
- Add comments only where they explain a non-obvious decision.

Tests:

- Run the full test suite after each small refactor.
- Add regression tests only when you discover untested behavior.

Definition of done:

- The code is smaller or clearer than before.
- Public APIs are intentional.
- Domain rules are easy to find.
- Tests still pass.

Reflection:

- Which Java idioms now feel natural?
- Where did you overuse patterns because they seemed "Java-like"?

### Day 9: Reporting, Dates, and Time

Build goal:

Generate weekly study summaries.

Concepts:

- `java.time`.
- `Instant`, `LocalDate`, `ZoneId`, `Duration`.
- Time zones.
- Grouping and aggregation.
- Sorting.
- Formatting output.
- Deterministic tests with injected clocks.

Feature behavior:

- Show total minutes studied this week.
- Show minutes per topic.
- Show completed versus planned sessions.
- Sort topics by total minutes descending.

Exercises:

- Add timestamps to sessions.
- Introduce `Clock` where current time is needed.
- Generate a weekly summary for a requested date.
- Format output for the CLI.

Tests:

- Summary includes only sessions in the selected week.
- Summary groups by topic.
- Summary sorts correctly.
- Tests do not depend on the real current time.

Definition of done:

- Weekly summaries are deterministic.
- Date and time logic is tested around week boundaries.
- You can explain why `Clock` is better than calling `Instant.now()` deep in business logic.

Reflection:

- Why is time a dependency?
- What bugs become likely when code uses the system clock directly?

### Day 10: Packaging, Review, and Next Steps

Build goal:

Package the app, review the codebase, and create a learning map for what comes next.

Concepts:

- Build lifecycle.
- Executable JARs.
- Dependency scopes.
- Versioning.
- Logging configuration.
- Basic release hygiene.
- Code review mindset.

Exercises:

- Package the app.
- Run it from the packaged artifact.
- Review all dependencies.
- Review all public classes and methods.
- Review test coverage by behavior, not percentage.
- Write a short architecture note.

Definition of done:

- The app can be run outside the IDE.
- `mvn test` passes.
- The README explains how to run the app.
- You can describe the architecture in five minutes.
- You have a list of next topics to study.

Reflection:

- What part of Java now feels most different from JavaScript?
- What Java habit improved your design most?
- What still feels mechanical?

## Daily Study Routine

For a practical test-first workflow, see [TDD Guide](guides/TDD.md).

Use this loop every day:

1. Read the day's concepts.
2. Write down what you expect the code to look like.
3. Implement the smallest useful slice.
4. Add or update tests.
5. Run `mvn test`.
6. Refactor only after tests pass.
7. Ask which SOLID principle, if any, the day's design exercised.
8. Write down one Java idiom you learned.
9. Write down one thing that still feels unclear.

Do not spend the first hour reading documentation passively. Build first, then read docs to answer specific questions.

## Testing Standards

Use these defaults:

- JUnit 5 for all tests.
- AssertJ for assertions.
- Mockito only when verifying collaboration at a boundary.
- Temporary directories for file tests.
- Fixed `Clock` for time tests.
- Parameterized tests for validation matrices.

Good test names:

```text
createsTopicWithNormalizedName
rejectsBlankTopicName
addingSessionForMissingTopicFails
weeklySummaryExcludesSessionsOutsideSelectedWeek
loadingCorruptJsonFailsWithStorageException
```

Avoid test names like:

```text
testAdd
testService
shouldWork
```

A useful test usually has this shape:

```text
Given a clear starting state
When one behavior happens
Then the externally visible result is correct
```

Prefer state assertions over interaction assertions:

- Good: after adding a session, listing sessions returns it.
- Sometimes useful: repository `save` is called after a mutating command.
- Usually bad: every helper method is called in a specific order.

## Java Idioms to Practice

Prefer:

- Constructor injection.
- Small immutable value objects.
- Records for simple immutable carriers.
- Interfaces at real boundaries.
- Collection interfaces in public method signatures.
- `List.copyOf`, `Set.copyOf`, and defensive copies.
- `Objects.requireNonNull` when null would be a programmer error.
- Clear unchecked exceptions for domain validation failures.
- `java.time` for all time logic.
- Package-private classes when possible.
- Tests that describe behavior.
- SOLID principles used as review questions, not as pressure to over-abstract.

Avoid:

- Public mutable fields.
- Returning internal mutable collections.
- Using `Optional` for fields or parameters by default.
- Catching `Exception` broadly.
- Printing from deep business logic.
- Calling `System.currentTimeMillis()` or `Instant.now()` inside domain logic.
- Adding abstractions before there are two real implementations or a clear boundary.
- Creating interfaces or factories only to look "object-oriented."
- Mocking value objects.
- Using Guice from inside business classes.

## JavaScript-to-Java Translation Notes

Modules:

- JavaScript uses files and imports as module boundaries.
- Java uses packages and visibility. File structure should match package names.

Types:

- TypeScript types disappear at runtime.
- Java types are compiled into bytecode metadata and affect overloads, reflection, generics constraints, and tooling.

Objects:

- JavaScript objects are flexible dictionaries with prototypes.
- Java objects have declared fields and methods. Shape changes are compile-time design decisions.

Equality:

- JavaScript commonly uses value-ish checks through libraries or custom comparisons.
- Java has identity equality with `==` for objects and value equality with `equals`.
- Records give you value equality automatically.

Null:

- Java has `null`.
- Java does not have TypeScript's built-in `strictNullChecks`.
- Use constructor validation, clear contracts, and tests.

Errors:

- Java has checked and unchecked exceptions.
- Do not create checked exceptions for normal domain validation in this project.
- Translate low-level I/O failures at the storage boundary.

Collections:

- JavaScript arrays are very flexible.
- Java separates `List`, `Set`, `Map`, and many implementations.
- Prefer programming to collection interfaces.

Async:

- JavaScript makes async central.
- Java has threads, executors, futures, virtual threads, and reactive libraries.
- Postpone advanced concurrency until you are comfortable with core Java.

## Suggested Milestones

Milestone 1:

- Maven project exists.
- App starts.
- One test passes.

Milestone 2:

- Domain model exists.
- Validation is tested.
- Equality behavior is understood.

Milestone 3:

- In-memory service supports topics and sessions.
- Collections are used safely.

Milestone 4:

- CLI commands call the service.
- User errors produce friendly messages.

Milestone 5:

- JSON persistence works.
- Persistence is tested with temporary files.

Milestone 6:

- Guice wires the application.
- Business code remains Guice-free.

Milestone 7:

- Weekly summary works.
- Time is deterministic in tests.

Milestone 8:

- App is packaged.
- Tests pass.
- Architecture is explainable.

## Stretch Goals

Only attempt these after the core course is done:

- Replace hand-written CLI parsing with Picocli.
- Add SQLite persistence with JDBC or Jdbi.
- Add property-based tests with jqwik.
- Add Spotless formatting.
- Add Error Prone.
- Add import/export commands.
- Add a simple HTTP API with Javalin or Spring Boot.
- Replace JSON files with Postgres and Testcontainers.
- Add GitHub Actions CI.

Recommended order:

1. Picocli.
2. Spotless.
3. SQLite or Jdbi.
4. GitHub Actions.
5. Spring Boot.

Do not jump to Spring Boot before you can explain the current app's object graph, persistence boundary, and tests. Frameworks are easier to use well when they are solving problems you already understand.

## Course Completion Checklist

You are done with this course when you can answer these without looking them up:

- What is the difference between a class and a record?
- When should a field be `final`?
- Why should public methods avoid returning mutable internal collections?
- What is the difference between `==` and `equals`?
- When should you use an interface?
- What belongs in the domain layer?
- What belongs at the application boundary?
- Why is `Clock` injectable?
- What problem does Guice solve?
- Why should business classes not depend on Guice APIs?
- What makes a test brittle?
- When is Mockito useful?
- What does Maven do during `test`, `package`, and `verify`?

You are also done when you can make a small change safely:

1. Add a new field or rule.
2. Update the domain.
3. Update persistence.
4. Update CLI behavior.
5. Add tests.
6. Run the suite.
7. Explain the design tradeoff.

## Recommended References

Use references to answer specific questions while building:

- The Java Tutorials from Oracle.
- Effective Java by Joshua Bloch.
- JUnit 5 User Guide.
- AssertJ documentation.
- Mockito documentation.
- Jackson documentation.
- Google Guice wiki.
- Maven documentation.

Effective Java is dense for a beginner. Use it as a companion, not as a day-one textbook.

## First Task

Start with Day 1.

Create the Maven project, add the main class, print a help message, and get one test passing.

Keep the first version deliberately small. The purpose of Day 1 is to make the build-test-run loop feel automatic.
