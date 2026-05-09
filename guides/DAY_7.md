# Day 7 Guide: Testing Methodology and Test Design

This guide is the fast path for Day 7. Days 1-2 gave you domain objects. Day 3 gave you service and repository behavior. Day 4 gave you a CLI boundary. Day 5 gave you durable JSON storage. Day 6 moved construction wiring into Guice.

Day 7 is about test judgment.

The key mental shift:

```text
Good tests describe behavior.
Weak tests describe implementation.
```

Today you are not trying to maximize test count. You are trying to make the existing suite easier to trust, easier to read, and less brittle when the implementation changes.

## Day 7 Goal

Review and improve the test suite so each layer is tested at the right level:

```text
domain       invariants and value semantics
application  use cases and business rules
storage      persistence behavior with temporary files
cli          user-facing command behavior, output, and exit codes
config       one small Guice wiring smoke test
```

The final app flows should be protected:

```text
create topics
list topics
record study sessions
list sessions
persist and reload topics and sessions
route CLI commands
show useful errors
eventually generate summaries
```

If a test does not protect one of those flows, ask whether it should exist.

## What Not To Do Today

Avoid these traps:

```text
do not mock records
do not mock value objects
do not test private methods
do not add tests only because a class exists
do not verify internal call order unless order is real behavior
do not make every test go through Guice
do not add Mockito or AssertJ just to use a new tool
```

The course mentions Mockito and AssertJ because they are common Java testing tools. That does not mean they are automatically needed today.

Use tools when they clarify the test. Do not use tools to make simple tests look more advanced.

## Your Current Test Shape

Your suite already has a useful layered shape:

```text
domain tests
  TopicTest
  TopicNameTest
  TopicIdTest
  StudySessionTest
  StudySessionIdTest
  TagTest

application tests
  StudyLogServiceTest

storage tests
  InMemoryStudyLogRepositoryTest
  JsonStudyLogRepositoryTest
  JsonStorageHelperTest

cli tests
  TopicCommandTest
  SessionCommandTest
  SummaryCommandTest
  StudyLogCommandRunnerTest
  CommandHelperTest

config tests
  StudyLogModuleTest
```

That is a good starting point. Day 7 is about improving quality, not replacing the suite.

## Behavior Over Classes

Do not start with:

```text
This class exists, so it needs a test.
```

Start with:

```text
What behavior would make the app wrong if it broke?
```

Examples:

```text
Tag normalizes whitespace and casing.
TopicName rejects blank input.
StudySession cannot be completed before it starts.
JsonStudyLogRepository reloads saved sessions.
SessionCommand returns invalid arguments for malformed input.
StudyLogModule can build the top-level runner.
```

Those are behaviors worth testing.

Less useful:

```text
getter returns field
private helper was called
constructor stores object reference
enum has exact declaration order
Guice called a provider method
```

Those may be implementation details unless they are tied to a user-facing or domain-facing contract.

## Test Layers

Think of the suite as layers.

### Domain Tests

Domain tests should be fast, direct, and framework-light.

They should answer:

```text
Can invalid domain objects exist?
Do value objects normalize consistently?
Do state transitions enforce rules?
Are defensive copies protecting mutable inputs?
```

Good domain test subjects:

```text
TopicName
Tag
TopicId
StudySessionId
Topic
StudySession
SessionStatus if behavior is added
```

Example behavior:

```text
new Tag("  Java\nBasics  ") -> "java basics"
new TopicName(" ") -> IllegalArgumentException
new StudySession(..., minutes = 0, ...) -> IllegalArgumentException
session.tags() cannot be mutated by the caller
```

Domain tests should not use:

```text
Guice
Jackson
temporary files
Mockito
real CLI output
```

If a domain test needs one of those, something is probably crossing a boundary.

### Service Tests

Service tests should describe use cases.

They should answer:

```text
Can a topic be added?
Are duplicate topics rejected?
Can a session be added for an existing topic?
Is a missing topic rejected?
Are raw tag strings converted into Tag values?
Can sessions be listed by topic?
```

For this project, an in-memory repository is usually better than a mock:

```java
StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
```

That keeps the test close to real behavior while staying fast.

A mock repository would only be useful if the behavior you need to prove is specifically an interaction boundary, such as:

```text
service calls saveSession exactly once after constructing a valid session
```

Most of the time, state-based assertions are clearer:

```text
after addSession, listSessions contains the saved session
```

### Storage Tests

Storage tests are integration tests with the file system.

They should answer:

```text
Does missing JSON mean empty storage?
Does invalid JSON fail clearly?
Does saving a topic write durable data?
Does a fresh repository reload saved data?
Does saving a session preserve topic identity, notes, minutes, tags, and status?
Are returned collections unmodifiable?
```

Use JUnit's temporary directory support so tests do not touch real user files:

```java
@TempDir
Path tempDir;
```

Storage tests are allowed to know:

```text
Path
Files
JSON repository behavior
```

They should not rely on:

```text
logs/topics.json
logs/sessions.json
current working directory
existing local CLI data
```

### CLI Tests

CLI tests should describe what the user experiences.

They should answer:

```text
What exit code is returned?
What is printed to stdout?
What is printed to stderr?
Does a command route to the correct behavior?
Does invalid input show useful usage text?
```

Use `StringWriter` and `PrintWriter` for output:

```java
StringWriter outStringWriter = new StringWriter();
PrintWriter out = new PrintWriter(outStringWriter, true);
```

Then assert on:

```text
outStringWriter.toString()
errStringWriter.toString()
exit code
service/repository state
```

CLI tests are allowed to care about exact strings when the string is user-facing behavior. But avoid making formatting more brittle than necessary while the interface is still evolving.

### Config Tests

Guice tests should be tiny.

Your `StudyLogModuleTest` should not retest command parsing, repositories, or services. It should prove the wiring can build the top-level object:

```text
injectorCreatesStudyLogCommandRunner
```

That is enough for Day 7.

Do not mock Guice. Do not test Guice internals. Test your wiring only at the top-level object boundary.

## Unit, Integration, And End-To-End

These terms are less about file names and more about how much of the system is involved.

### Unit Test

A focused test of one small behavior with minimal collaborators.

Examples:

```text
TagTest
TopicNameTest
StudySessionTest
CommandHelperTest
```

Unit tests should be fast and deterministic.

### Integration Test

A test that exercises multiple real parts together.

Examples:

```text
JsonStudyLogRepositoryTest with temporary files
StudyLogServiceTest with InMemoryStudyLogRepository
StudyLogModuleTest with real Guice injector
```

Integration tests are still controlled. They should not depend on real local user data.

### End-To-End Test

A test that runs the app like a user would.

For this CLI app, that might eventually mean:

```text
run ./studylog topic add java
run ./studylog session add java 10 "notes" "java"
run ./studylog session list
assert output
```

You do not need a large end-to-end suite yet. A small smoke test may be useful later, especially once Day 8-10 features are in place.

## Arrange, Act, Assert

Most tests should have a simple shape:

```java
// Arrange
StudyLogService service = new StudyLogService(new InMemoryStudyLogRepository());
String topicName = "java";

// Act
Topic topic = service.addTopic(topicName);

// Assert
assertEquals(topicName, topic.name().value());
```

You do not need literal comments in every test. The important part is the structure:

```text
setup
behavior under test
assertion
```

If a test has many setup lines, consider whether a small fixture helps.

If a fixture hides the important setup, simplify it.

## Test Names

Test names are documentation.

Prefer behavior names:

```text
constructorRejectsNullRepository
addTopicRejectsDuplicateTopic
listSessionsForTopicReturnsOnlyMatchingSessions
readJsonFileThrowsStorageExceptionForInvalidJson
parseArgsPrintsCommandUsageTextForEmptyArgs
```

Avoid vague names:

```text
testAdd
testConstructor
repositoryWorks
happyPath
shouldWork
```

A useful test name usually answers:

```text
when this condition happens, what behavior is expected?
```

## Parameterized Tests

Use parameterized tests when the behavior is the same and only the input changes.

Good use:

```text
blank strings are rejected
invalid minutes are rejected
invalid command argument counts are rejected
unnormalized tags normalize to expected values
```

Use `@ValueSource` when one input is enough:

```java
@ParameterizedTest
@ValueSource(strings = { "", " ", "\n", "\t" })
public void constructorRejectsBlankValue(String invalidValue) {
    assertThrows(IllegalArgumentException.class, () -> new TopicName(invalidValue));
}
```

Use `@CsvSource` when input maps to expected output:

```java
@ParameterizedTest
@CsvSource({
    "' Java ', java",
    "'java\nbasics', 'java basics'",
    "'  SOLID   principles  ', 'solid principles'"
})
public void constructorNormalizesValue(String rawValue, String expectedValue) {
    Tag tag = new Tag(rawValue);

    assertEquals(expectedValue, tag.value());
}
```

Use `@MethodSource` when the data is more complex than strings or primitives:

```text
sets
lists
domain objects
arrays
records used as fixtures
```

Parameterization is a readability tool. If the data table is harder to read than separate tests, keep separate tests.

## State-Based Assertions

Prefer checking state when state is the business outcome.

Good:

```text
after saveTopic, listTopics contains that topic
after saveSession, listSessions returns one session
after addSession, tags are normalized Tag values
```

Less useful:

```text
verify repository.saveTopic was called
verify listTopics was called before saveTopic
```

Interaction verification is useful only when the interaction itself is the behavior.

For your app, most behavior is state-based:

```text
topics exist
sessions exist
files contain reloadable data
commands print output
exit codes signal success or invalid input
```

## Mockito Guidance

Mockito is useful when a real collaborator is:

```text
slow
unavailable
non-deterministic
external
hard to set up
important specifically as an interaction boundary
```

Examples where Mockito might be justified later:

```text
a clock used for weekly summaries
an external API client
a notifier/email sender
a repository failure path that is hard to trigger otherwise
```

Examples where Mockito is probably unnecessary in this project:

```text
mocking Tag
mocking TopicName
mocking Topic
mocking StudySession
mocking InMemoryStudyLogRepository
mocking JsonStorageHelper when a temp file test is clearer
```

If you add Mockito, start with one focused test. Do not convert the suite to mocks.

Mockito's basic pattern is:

```java
StudyLogRepository repository = mock(StudyLogRepository.class);
when(repository.findTopicByName(topicName)).thenReturn(Optional.of(topic));

StudyLogService service = new StudyLogService(repository);

service.addSession(topicName, 10, "notes", Set.of("java"));

verify(repository).saveSession(any(StudySession.class));
```

This proves an interaction. It does not prove persistence or final state. Use it only when that is the right tradeoff.

## AssertJ Guidance

AssertJ can make collection and exception assertions more readable:

```java
assertThat(topics)
    .extracting(topic -> topic.name().value())
    .containsExactlyInAnyOrder("java", "guice");
```

But your project currently uses JUnit assertions well. Do not add AssertJ just because Day 7 mentions it.

A good time to add AssertJ is when collection assertions become noisy enough that the test's intent is hard to read.

Until then, this is fine:

```java
assertTrue(topics.stream().anyMatch(topic -> topic.name().equals(expectedName)));
```

## What To Review Today

Move through the suite by layer.

### 1. Domain Tests

Ask:

```text
Are validation rules tested?
Are normalization rules tested?
Are defensive copies tested where collections exist?
Are equality expectations clear for records and value objects?
Are entity identity decisions explicit?
```

Likely useful checks:

```text
Tag rejects null
Tag rejects blank
Tag normalizes casing and whitespace
TopicName rejects null and blank
TopicName normalizes consistently
StudySession rejects null topic
StudySession rejects invalid minutes
StudySession rejects null tags
StudySession rejects tags containing null
StudySession returns an unmodifiable/copy tag set
```

Do not over-test records that only expose generated accessors unless the record has validation or normalization logic.

### 2. Service Tests

Ask:

```text
Do tests describe app use cases?
Do duplicate topics fail at the service layer?
Does addSession reject missing topics?
Does addSession convert raw tag strings?
Does listSessionsForTopic use topic name lookup correctly?
```

Prefer in-memory repository tests here.

The service is where user intent becomes domain operations:

```text
raw string -> TopicName
raw strings -> Set<Tag>
topic name -> existing Topic
new session -> repository.saveSession
```

### 3. Storage Tests

Ask:

```text
Do JSON tests use @TempDir?
Do they prove reload with a fresh repository?
Do they cover missing file and corrupt file separately?
Do in-memory and JSON repositories satisfy the same behavioral contract?
Are returned lists unmodifiable?
```

This is where duplication between `InMemoryStudyLogRepositoryTest` and `JsonStudyLogRepositoryTest` is acceptable if it proves both implementations obey the same contract.

Do not make JSON tests depend on the exact file formatting unless formatting is a user-facing or compatibility requirement.

### 4. CLI Tests

Ask:

```text
Does each command test valid and invalid args?
Do tests capture stdout and stderr separately?
Do invalid args return INVALID_ARGUMENTS?
Do successful commands return SUCCESS?
Are usage messages tested at the command boundary?
```

For CLI tests, exact output is behavior. But keep output tests focused:

```text
contains the important message
or equals the full output when the command contract is stable
```

### 5. Guice Config Test

Ask:

```text
Can Guice create the top-level runner?
```

That is enough.

Do not write tests for every provider method unless there is real custom behavior.

## Test Smells

Watch for these.

### Overspecified Tests

Symptom:

```text
a harmless refactor breaks many tests
```

Possible cause:

```text
tests verify private method effects
tests assert internal call order
tests know too much about storage internals
```

Fix:

```text
assert public behavior instead
```

### Underspecified Tests

Symptom:

```text
tests pass while CLI behavior is visibly wrong
```

Possible cause:

```text
tests only check exit code
tests do not assert output
tests do not inspect saved state
```

Fix:

```text
assert the user-visible result
```

### Fixture Too Large

Symptom:

```text
every test uses one giant fixture but only needs one field
```

Possible cause:

```text
fixture grew with the test file
```

Fix:

```text
split helpers by scenario
inline simple setup
keep fixture records small
```

### Mock Too Deep

Symptom:

```text
test has several mocks and many when(...) lines
```

Possible cause:

```text
class has too many dependencies
test is too far from behavior
```

Fix:

```text
use a real simple collaborator
or reconsider the design boundary
```

## Refactoring Tests Safely

When improving tests, keep feedback loops short.

Recommended rhythm:

```text
choose one test class
rename unclear tests
run that class
remove redundant assertions
run that class
add one missing behavior test
run that class
run mvn test before moving on
```

Useful commands:

```sh
make test-class TopicTest
make test-method CLASS=TopicTest METHOD=nameMustNotBeBlank
mvn -q test
```

Use the exact commands your Makefile supports. If a command does not match the Makefile, prefer Maven directly:

```sh
mvn -q -Dtest=TopicTest test
mvn -q -Dtest=TopicTest#nameMustNotBeBlank test
```

## Suggested Day 7 Work Plan

### Step 1: Inventory The Suite

Create a short note with each test class and its purpose:

```text
TagTest                         tag validation and normalization
TopicNameTest                   topic-name validation and lookup normalization
StudySessionTest                session invariants and status transitions
StudyLogServiceTest             topic/session use cases
JsonStudyLogRepositoryTest      durable repository contract
SessionCommandTest              session CLI parsing/output/exit codes
StudyLogModuleTest              Guice wiring smoke test
```

If you cannot explain a test class's purpose, inspect whether it should be renamed, rewritten, or removed.

### Step 2: Rename Unclear Tests

Focus on names that do not describe behavior.

Good pattern:

```text
methodUnderTestDoesExpectedBehaviorWhenCondition
```

Examples:

```text
addTopicRejectsDuplicateTopic
saveSessionOverwritesExistingSessionWithSameId
parseArgsPrintsUsageForEmptyArgs
```

### Step 3: Remove Redundant Assertions

Some assertions only duplicate another assertion in the same test.

Example:

```java
assertEquals(1, sessions.size());
assertEquals(session, sessions.getFirst());
```

The size assertion may be useful if it clarifies the behavior. But if another assertion already proves the important behavior, remove noise.

Do not remove assertions mechanically. Ask what behavior the assertion protects.

### Step 4: Look For Missing Behavior

Add tests only where there is a meaningful gap.

Possible gap categories:

```text
invalid input
duplicate data
missing data
reload behavior
unmodifiable collections
stdout/stderr output
exit codes
```

### Step 5: Consider Parameterization

Good candidates:

```text
blank strings
invalid minutes
invalid argument counts
normalization examples
```

Do not parameterize unrelated behavior into one complicated table.

### Step 6: Run The Suite

Before finishing:

```sh
mvn -q test
```

If the suite fails, do not move on. Read the first failure and fix the cause.

## Suggested Review Questions By Class

Use these while reviewing.

### Domain

```text
Does each domain test protect a rule that belongs in the domain?
Are null and blank cases handled consistently?
Are collection-returning methods protected against mutation?
Are test names behavior-oriented?
```

### Application

```text
Do service tests read like use cases?
Do they avoid Guice?
Do they use a real simple repository?
Do they prove behavior through returned state?
```

### Storage

```text
Does each repository implementation satisfy the same contract?
Do JSON tests avoid real logs/ files?
Do tests distinguish missing files from corrupt files?
Do tests prove save and reload with a fresh repository instance?
```

### CLI

```text
Does each command test output and exit code?
Are stdout and stderr separated?
Are invalid-argument cases useful rather than exhaustive noise?
Are exact output assertions stable enough to be worth keeping?
```

### Config

```text
Does the module test catch broken Guice bindings?
Does it avoid retesting business behavior?
```

## When A Test Should Be Deleted

Deleting a test can be the right move.

Consider deleting or rewriting when:

```text
the test only proves a private helper exists
the test duplicates another clearer test
the test fails during harmless refactors
the test checks generated record accessors with no validation
the tested class no longer has a purpose in the final app
```

Before deleting, ask:

```text
What bug would this test catch?
Is that bug already caught by a better test?
```

If yes, delete or simplify.

## When A Direct Test Is Still Worth It

A helper or DTO can deserve direct tests when it protects important behavior.

Examples:

```text
JsonStorageHelper wraps IO/Jackson failures in StorageException
CommandHelper slices command args correctly
TopicData converts between JSON shape and domain shape
StudySessionData preserves persisted fields
```

The rule is not "never test helpers."

The rule is:

```text
test helpers when helper behavior matters independently
```

## Boundary Examples In This App

### Good Boundary

`StudyLogService` depends on:

```text
StudyLogRepository
```

not:

```text
JsonStudyLogRepository
Path
ObjectMapper
Guice Injector
```

This makes service tests simple.

### Good Storage Boundary

`JsonStudyLogRepository` knows:

```text
Path
JsonStorageHelper
DTOs
Jackson indirectly through helper/DTO handling
```

That is acceptable because JSON persistence is its responsibility.

### Good CLI Boundary

Command tests know:

```text
args
exit code
stdout
stderr
service-visible state
```

They should not know how JSON files are written.

## Day 7 Completion Checklist

You are ready to move on when:

```text
test names describe behavior
domain tests protect domain rules
service tests describe use cases
storage tests use temporary files
CLI tests assert exit codes and important output
Guice has only a small wiring smoke test
unnecessary mocks are avoided
parameterized tests are used where they improve clarity
mvn -q test passes
```

## Self-Check

Answer these before Day 8:

```text
Which tests catch broken domain rules?
Which tests catch broken persistence?
Which tests catch broken CLI routing?
Which tests are integration tests rather than unit tests?
Which tests feel brittle?
Which production bug might still slip through?
When would Mockito be better than a real in-memory object?
What makes a test name useful?
```

## Reflection

Write a short note:

```text
The test that gives me the most confidence is...
The test that feels most brittle is...
One test I removed or simplified was...
One behavior that still needs better coverage is...
The main testing habit I want to keep is...
```

Day 7 is successful if the suite feels more like a behavioral safety net and less like a list of implementation details.
