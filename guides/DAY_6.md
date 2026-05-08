# Day 6 Guide: Dependency Injection With Constructors, Then Guice

This guide is the fast path for Day 6. Day 3 gave you a service and repository boundary. Day 4 gave you CLI command objects. Day 5 gave you JSON persistence. Day 6 makes the object graph explicit, then introduces Guice as a wiring tool.

The key mental shift:

```text
Dependency injection is not Guice.
Dependency injection means objects receive dependencies from outside.
Guice is one tool for assembling those dependencies.
```

Today you are not changing business behavior. You are not adding new CLI commands, new domain rules, or a new storage format. You are organizing object creation so the runnable app is wired deliberately and business code remains plain Java.

## Day 6 Goal

Clean up application wiring so:

```text
constructors remain explicit
App has a clear composition root
StudyLogRepository can be bound to JsonStudyLogRepository
Guice creates the top-level runnable object
domain, service, storage, and command behavior stay Guice-free
```

Likely new types:

```text
StudyLogModule
possibly a small app/runner factory or bootstrap class
possibly provider methods for Path and PrintWriter
```

Each type should have a purpose in the final app:

```text
StudyLogModule     app dependency wiring
App                process entry point
Guice injector     object graph builder at the edge
```

The important design target:

```text
You should be able to remove Guice and still understand how to wire the app manually.
```

If adding Guice forces changes to domain objects, service methods, repository methods, or command parsing behavior, pause. Guice should not leak into business code.

## Current Object Graph

Before Guice, write down what `App` currently constructs.

Your current runtime object graph is roughly:

```text
Path topicsFilePath
Path sessionsFilePath
JsonStudyLogRepository
StudyLogService
PrintWriter out
PrintWriter err
StudyLogCommandRunner
  TopicCommand
  SessionCommand
  SummaryCommand
```

That is the whole Day 6 target. Guice does not create a new architecture. It just moves this construction into a module/composition root.

The manual version is still valuable:

```java
Path topicsFilePath = Path.of("logs", "topics.json");
Path sessionsFilePath = Path.of("logs", "sessions.json");
StudyLogRepository repository = new JsonStudyLogRepository(topicsFilePath, sessionsFilePath);
StudyLogService service = new StudyLogService(repository);
StudyLogCommandRunner runner = new StudyLogCommandRunner(service, out, err);
```

If you cannot explain this graph manually, Guice will make the app harder to understand, not easier.

## Suggested Package Layout

Keep Guice setup near application configuration, not in the domain:

```text
src/main/java/com/example/studylog/App.java
src/main/java/com/example/studylog/config/StudyLogModule.java
```

or:

```text
src/main/java/com/example/studylog/bootstrap/StudyLogModule.java
```

Either package name is fine. The rule matters more than the name:

```text
domain       no Guice
application  no Guice
storage      no Guice required
cli          no Guice required
config       Guice modules and app wiring
App          creates injector and starts the app
```

Avoid putting Guice annotations or injector calls into domain objects. Domain objects should still make sense if Guice disappears.

## Dependency Injection Without A Framework

Constructor injection is already in your code.

Example:

```java
public StudyLogService(StudyLogRepository repository) {
    Objects.requireNonNull(repository, "repository must not be null");
    this.repository = repository;
}
```

`StudyLogService` does not create `JsonStudyLogRepository`. It receives a `StudyLogRepository`.

That is dependency injection.

The dependency is:

```text
StudyLogService needs StudyLogRepository
```

The injection style is:

```text
constructor parameter
```

The benefit:

```text
tests can pass InMemoryStudyLogRepository
the app can pass JsonStudyLogRepository
the service code does not change
```

Guice should preserve this pattern. It should call your constructors; it should not replace clear constructors with hidden field mutation.

## Composition Root

A composition root is the place where concrete dependencies are chosen.

In a small CLI app, `App.main` or `App` is a natural composition root:

```text
main receives args
main builds the object graph
main asks the runner to parse args
main exits with the returned code
```

Once Guice is introduced, the composition root changes slightly:

```text
main creates Injector
Injector creates top-level runner/app object
main invokes that object
```

The important rule:

```text
Only the composition root should know Guice exists.
```

Bad direction:

```java
public class StudyLogService {
    private final Injector injector;
}
```

Good direction:

```java
public class StudyLogService {
    private final StudyLogRepository repository;
}
```

Business classes should ask for their actual dependencies, not for a container that can find anything.

## Adding Guice

You will likely add the Guice dependency to `pom.xml`.

Conceptually:

```xml
<dependency>
  <groupId>com.google.inject</groupId>
  <artifactId>guice</artifactId>
  <version>...</version>
</dependency>
```

Use the latest stable version available to Maven Central when you add it. Keep the dependency in normal compile scope because the app uses it at runtime.

After adding the dependency, run:

```text
mvn test
```

This confirms the project still resolves and compiles before wiring changes begin.

## Guice Vocabulary

You only need a small subset at first.

```text
Injector
  Guice object that builds the object graph

Module
  class that declares bindings

Binding
  rule that says which implementation satisfies which type

Provider
  method or object that creates values requiring custom construction
```

Example binding:

```java
bind(StudyLogRepository.class).to(JsonStudyLogRepository.class);
```

That means:

```text
When something asks for StudyLogRepository,
create/provide JsonStudyLogRepository.
```

Guice can construct classes when it knows how to satisfy their constructor parameters. If a constructor needs a `Path`, `PrintWriter`, or special value, you often provide it with a provider method.

## Constructor Injection With Guice

Guice commonly uses `@Inject` to identify injectable constructors.

Example:

```java
public class StudyLogService {
    private final StudyLogRepository repository;

    @Inject
    public StudyLogService(StudyLogRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }
}
```

But be conservative. If a class has exactly one constructor, modern Guice can often still need `@Inject` depending on setup and version. Adding `@Inject` to application/service/CLI constructors is acceptable, but do not put Guice-specific logic into those classes.

This is acceptable:

```java
@Inject
public StudyLogCommandRunner(StudyLogService service, PrintWriter out, PrintWriter err) { ... }
```

This is not:

```java
public StudyLogCommandRunner(Injector injector) { ... }
```

`@Inject` says "Guice may call this constructor." `Injector` says "this class can now ask for anything." The second one is service-locator style.

## Binding The Repository

You already have a real interface boundary:

```java
public interface StudyLogRepository {
    void saveTopic(Topic topic);
    Optional<Topic> findTopicByName(TopicName name);
    List<Topic> listTopics();
    void saveSession(StudySession session);
    List<StudySession> listSessions();
    List<StudySession> listSessionsForTopic(Topic topic);
}
```

That interface exists because storage can vary:

```text
InMemoryStudyLogRepository
JsonStudyLogRepository
future SQLite/Postgres repository
```

So binding it in Guice is meaningful:

```java
bind(StudyLogRepository.class).to(JsonStudyLogRepository.class);
```

Do not create new interfaces only because Guice can bind interfaces. Use interfaces where there is a real boundary or substitution point.

## Values That Need Providers

Some dependencies are not good candidates for simple class binding:

```text
Path topicsFilePath
Path sessionsFilePath
PrintWriter out
PrintWriter err
```

They need values:

```java
Path.of("logs", "topics.json")
Path.of("logs", "sessions.json")
new PrintWriter(System.out, true)
new PrintWriter(System.err, true)
```

Guice provider methods are useful for this.

A provider method is a method in a module that returns the dependency:

```java
@Provides
Path provideTopicsFilePath() {
    return Path.of("logs", "topics.json");
}
```

However, you have two `Path` values and two `PrintWriter` values. If you bind by raw type alone, Guice cannot know which `Path` is for topics and which is for sessions.

That introduces the need for qualifiers.

## Qualifiers

When two dependencies have the same Java type but different meanings, use a qualifier.

Examples:

```text
topics path      Path
sessions path    Path
stdout writer    PrintWriter
stderr writer    PrintWriter
```

You can qualify them with Guice's `@Named`:

```java
@Provides
@Named("topicsFilePath")
Path provideTopicsFilePath() {
    return Path.of("logs", "topics.json");
}
```

Then a constructor can request:

```java
public JsonStudyLogRepository(
    @Named("topicsFilePath") Path topicsFilePath,
    @Named("sessionsFilePath") Path sessionsFilePath) {
    ...
}
```

This is a useful lesson, but do not overdo it. If the qualifier setup starts to feel noisy, a small configuration object can be cleaner:

```java
public record StudyLogPaths(Path topicsFilePath, Path sessionsFilePath) {}
```

For Day 6, either approach is acceptable. `@Named` is useful because it teaches Guice qualifiers directly.

## Suggested First Refactor

Before Guice, make the top-level object graph easier to see.

Current `App` has:

```text
paths
repository
service
writers
runner
```

One small step is to extract creation into private methods:

```text
createRepository()
createService()
createRunner()
```

Or keep it inline if it remains easy to read.

The point is not to add ceremony. The point is to know exactly what Guice will later create.

## Suggested Guice Shape

Target shape:

```text
App.main
  creates Injector with StudyLogModule
  asks injector for StudyLogCommandRunner or AppRunner
  calls parseArgs(args)
  exits
```

Possible module responsibilities:

```text
bind StudyLogRepository -> JsonStudyLogRepository
provide topics Path
provide sessions Path
provide stdout PrintWriter
provide stderr PrintWriter
```

Keep the module boring. A Guice module should not contain business rules. It should answer:

```text
When the app needs this type, what concrete object should it receive?
```

## What Should Be Injected?

Good injection candidates:

```text
StudyLogRepository into StudyLogService
StudyLogService into command classes
PrintWriter into command classes
Path values into JsonStudyLogRepository
```

Usually not worth injecting yet:

```text
UUID generation
simple value objects
collection instances inside repositories
Jackson ObjectMapper outside JsonStorageHelper unless needed for tests
```

You already used manual constructor injection for `JsonStorageHelper` testing. That is a good example of dependency injection without Guice.

## Tests Should Mostly Ignore Guice

Most tests should keep doing what they already do:

```java
StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
```

This is good.

Do not rewrite every test to use Guice. That would make tests slower and harder to understand.

Useful Day 6 tests:

```text
service tests still instantiate dependencies directly
CLI tests still use in-memory repository or direct service
optional: one wiring test creates injector and gets the top-level runner
```

A wiring test is not testing Guice itself. It is testing that your bindings are complete.

Example intent:

```text
Injector can create StudyLogCommandRunner
```

That is enough.

## Service Locator Trap

Service locator style means passing around a container and asking it for dependencies inside business code.

Bad:

```java
public class SessionCommand {
    private final Injector injector;

    public int parseArgs(String[] args) {
        StudyLogService service = injector.getInstance(StudyLogService.class);
        ...
    }
}
```

Why this is bad:

```text
dependencies are hidden
tests are harder
classes can ask for anything
object graph is no longer obvious from constructors
```

Good:

```java
public class SessionCommand {
    private final StudyLogService service;

    public SessionCommand(StudyLogService service, PrintWriter out, PrintWriter err) {
        ...
    }
}
```

The constructor tells the truth.

## Interfaces And Guice

Guice does not mean "make everything an interface."

Good interface:

```text
StudyLogRepository
```

Reason:

```text
in-memory and JSON implementations both satisfy the same storage contract
```

Probably unnecessary interfaces right now:

```text
TopicCommandInterface
SessionCommandInterface
SummaryCommandInterface
StudyLogServiceInterface
```

Unless there is a real second implementation or boundary, extra interfaces add navigation cost without improving design.

## Scopes

Read Guice scopes lightly.

Scopes answer:

```text
How long should this object live?
```

Examples:

```text
new instance every injection
singleton per injector
request scoped in a web app
```

For this CLI, keep scope decisions boring. A single command invocation is short-lived. You probably do not need many explicit scopes today.

If you use `@Singleton`, use it only for things that are naturally one per app run:

```text
repository
service
command runner
```

Even then, be conservative. Correct wiring matters more than scope optimization.

## Suggested TDD Sequence

Use small steps.

### Step 1: Write The Manual Object Graph

Document or comment the current graph:

```text
Path -> JsonStudyLogRepository -> StudyLogService -> StudyLogCommandRunner
PrintWriter -> commands
```

You do not need a permanent document. You just need to understand what exists before Guice.

### Step 2: Add Guice Dependency

Add Guice to `pom.xml`.

Run:

```text
mvn test
```

Do not change app wiring until dependency resolution is clean.

### Step 3: Add A Module

Create something like:

```text
StudyLogModule
```

Put it near application configuration.

Minimum responsibility:

```text
bind StudyLogRepository to JsonStudyLogRepository
provide runtime values like paths and writers
```

### Step 4: Add Constructor Injection Markers

Add `@Inject` only where Guice needs it.

Likely candidates:

```text
StudyLogService constructor
StudyLogCommandRunner constructor
TopicCommand constructor
SessionCommand constructor
SummaryCommand constructor
JsonStudyLogRepository constructor
```

Keep constructor bodies as normal Java validation/assignment code.

### Step 5: Move App Wiring To Guice

Update `App` so it creates an injector and asks for the top-level object.

Keep `main` simple:

```text
create injector
get runner/app
parse args
System.exit(code)
```

### Step 6: Add One Wiring Test If Useful

Optional test:

```text
injector can create StudyLogCommandRunner
```

Use temporary paths if the test would otherwise touch real `logs/`.

Do not make every test use this injector.

### Step 7: Manual CLI Check

After tests pass:

```text
./studylog topic add java
./studylog session add java 10 "dependency injection" java,guice
./studylog session list
```

This proves the CLI still works after wiring changes.

## Common Design Questions

### Is Guice Dependency Injection?

Guice is a dependency injection framework. Dependency injection itself is the design pattern where objects receive dependencies from outside.

You already used DI before Guice:

```java
new StudyLogService(new InMemoryStudyLogRepository())
```

Guice automates that construction when the graph becomes larger.

### Should Domain Classes Use `@Inject`?

Usually no for this project.

Domain objects like `Topic`, `Tag`, and `StudySession` are created with data, not app services. They should stay plain and easy to construct in tests.

If you feel tempted to inject into a domain object, ask:

```text
Is this dependency actually part of the domain?
Or is this infrastructure leaking inward?
```

### Should Commands Be Created By Guice?

Maybe.

`StudyLogCommandRunner` currently creates command objects internally. That is acceptable while the app is small.

Two possible shapes:

```text
Guice creates StudyLogCommandRunner, runner creates subcommands
Guice creates StudyLogCommandRunner and injects subcommands
```

The first is simpler. The second exposes the full command graph to Guice.

For Day 6, prefer the simpler shape unless testing or wiring pressure suggests otherwise.

### Should JsonStorageHelper Be Bound?

Only if needed.

If `JsonStudyLogRepository` can create its own production helper and tests can still inject a helper through the package-private constructor, you may not need a Guice binding for `JsonStorageHelper`.

If Guice needs to construct `JsonStudyLogRepository` through its public constructor, binding paths may be enough.

### Should App Own File Paths?

Yes, conceptually.

File paths are runtime configuration. They belong near app wiring, not in domain or service code.

For the course, these are fine:

```java
Path.of("logs", "topics.json")
Path.of("logs", "sessions.json")
```

Later, you could move them to:

```text
environment variables
CLI flags
config file
user home directory
```

Do not add that today unless Day 6 wiring forces it.

## What Not To Build Today

Do not build:

```text
custom annotation frameworks
assisted injection
multibindings
request scopes
child injectors
runtime plugin loading
reflection-based command discovery
Spring-style configuration layers
```

Day 6 is already teaching enough:

```text
manual dependency injection
composition roots
Guice modules
bindings
providers
qualifiers
keeping framework code at the edge
```

Keep the scope tight.

## Day 6 Definition Of Done

You are done when:

```text
The manual object graph is understood.
Guice is added as a dependency.
A Guice module owns app wiring.
StudyLogRepository is bound to JsonStudyLogRepository.
Runtime paths and writers are provided intentionally.
The app runs through Guice wiring.
Domain classes do not import Guice.
Business classes do not call Injector.
Most tests remain Guice-free.
At least one wiring check exists if useful.
mvn test passes.
```

You should be able to explain:

```text
what constructor injection is
what a composition root is
why App/config can know Guice exists
why domain/service/storage behavior should stay framework-light
what problem Guice solved in this app
what complexity Guice added
how you would remove Guice and wire manually again
```

## Self-Check Questions

Before moving to Day 7, answer these:

```text
Which class creates the Guice injector?
Which package contains Guice modules?
Does any domain class import Guice?
Does any business class accept Injector?
Can StudyLogService still be tested with InMemoryStudyLogRepository directly?
Where is StudyLogRepository bound to JsonStudyLogRepository?
Where are JSON file paths chosen?
If Guice disappeared, what constructors would you call manually?
```

If the answer to "Does any business class accept Injector?" is yes, revisit the service-locator trap.

## Reflection

Write a short note:

```text
Did Guice make this app easier to wire?
Which dependencies were clearer with plain constructors?
Which dependencies benefited from provider methods?
What did you learn about interface bindings?
What would you watch for in a larger Guice codebase?
```

Day 6 should make the app wiring more deliberate, not more magical. The best result is that Guice feels like a small convenience over an object graph you already understand.
