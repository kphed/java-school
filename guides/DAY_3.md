# Day 3 Guide: Collections, Generics, and Service Methods

This guide is the fast path for Day 3. Day 1 gave you the Java/Maven feedback loop. Day 2 gave the app its domain vocabulary. Day 3 starts turning that vocabulary into use cases.

The key mental shift:

```text
Domain objects protect rules for one concept.
Services coordinate a user action across several concepts.
Repositories hide where those concepts are stored.
```

Today you are not building JSON persistence, CLI parsing, or Guice. You are building the in-memory application core that those later layers will call.

## Day 3 Goal

Create an in-memory service that can:

```text
add topics
reject duplicate topics
add study sessions
reject sessions for missing topics
list all sessions
list sessions for one topic
```

Suggested new types:

```text
StudyLogService
StudyLogRepository
InMemoryStudyLogRepository
```

Each type should have a purpose in the final app:

```text
StudyLogService              application use cases
StudyLogRepository           storage boundary
InMemoryStudyLogRepository   first storage implementation and fast test collaborator
```

The repository boundary matters because Day 5 replaces or supplements in-memory storage with JSON storage. The service should not need a rewrite when storage changes.

## Suggested Package Layout

Keep domain types where they are:

```text
src/main/java/com/example/studylog/domain
```

Create an application/service package for use cases:

```text
src/main/java/com/example/studylog/application
```

Create a repository/storage package for storage implementations:

```text
src/main/java/com/example/studylog/storage
```

One reasonable layout:

```text
src/main/java/com/example/studylog/application/StudyLogService.java
src/main/java/com/example/studylog/storage/StudyLogRepository.java
src/main/java/com/example/studylog/storage/InMemoryStudyLogRepository.java
```

Tests should mirror the package structure:

```text
src/test/java/com/example/studylog/application/StudyLogServiceTest.java
src/test/java/com/example/studylog/storage/InMemoryStudyLogRepositoryTest.java
```

You may choose slightly different package names. The important rule is dependency direction:

```text
domain       depends on nothing app-specific
application  depends on domain and repository boundary
storage      depends on domain and implements repository boundary
cli later    depends on application
```

The domain package should not import service or storage classes.

## What A Service Is

A service coordinates a use case.

For StudyLog, a service answers questions like:

```text
How does a user add a topic?
What happens if the topic already exists?
How does a user add a session for an existing topic?
What happens if the topic is missing?
How does a user list sessions for a topic?
```

The service should not replace domain validation.

Good split:

```text
Topic validates topic name.
Tag validates and normalizes tag value.
StudySession validates minutes, notes, topic, and tags.
StudyLogService checks cross-object rules such as duplicate topic names.
```

A duplicate topic is not a rule one `Topic` can enforce by itself. One `Topic` does not know which other topics exist. That is service/repository-level behavior.

## What A Repository Is

A repository hides storage details behind methods the application needs.

In Day 3, storage is just memory:

```text
Map
List
Set
```

In Day 5, storage becomes JSON and files.

The service should depend on the repository boundary rather than a concrete storage class. That is the Dependency Inversion Principle in a practical form:

```text
StudyLogService -> StudyLogRepository
InMemoryStudyLogRepository -> StudyLogRepository
JsonStudyLogRepository later -> StudyLogRepository
```

Do not make a repository interface because Java programmers like interfaces. Make it because storage is a real boundary in this app.

## Collections: List, Set, Map

Java separates common collection concepts into interfaces.

The three most important today:

```text
List   ordered sequence, duplicates allowed
Set    unique elements, no duplicates
Map    key-value lookup
```

Use `List` when order matters:

```text
list all study sessions in insertion order
```

Use `Set` when uniqueness matters:

```text
tags on a session
```

Use `Map` when lookup by key matters:

```text
find a topic by normalized name
```

The interface is usually the public type:

```java
List<StudySession> sessions()
Set<Tag> tags()
Map<String, Topic> topicsByName
```

The concrete implementation is usually chosen only when constructing:

```java
new ArrayList<>()
new HashSet<>()
new HashMap<>()
```

That separation is idiomatic Java.

## Interfaces Versus Implementations

You will see both:

```text
List         interface
ArrayList    implementation

Set          interface
HashSet      implementation

Map          interface
HashMap      implementation
```

Prefer this shape:

```java
private final List<StudySession> sessions = new ArrayList<>();
```

The field exposes the behavior the class needs: a list. The constructor chooses the implementation: `ArrayList`.

For public APIs, prefer:

```java
public List<StudySession> listSessions()
```

not:

```java
public ArrayList<StudySession> listSessions()
```

Returning `ArrayList` promises too much. It tells callers which concrete storage you used. Returning `List` says only what callers need to know: they get an ordered collection of sessions.

## Generics

Generics let Java collections say what they contain.

```java
List<StudySession>
Set<Tag>
Map<String, Topic>
```

This is similar to TypeScript:

```ts
StudySession[]
Set<Tag>
Map<string, Topic>
```

But Java generics are checked at compile time and erased at runtime. For this course, the practical habit is:

```text
Always specify the element type.
Avoid raw List, raw Set, and raw Map.
```

Avoid:

```java
List sessions;
Map topics;
```

Prefer:

```java
List<StudySession> sessions;
Map<String, Topic> topicsByNormalizedName;
```

The generic type makes bugs visible earlier. A `List<StudySession>` cannot accidentally accept a `Topic`.

## Defensive Copies

This is one of the most important Java lessons in Day 3.

If a class stores mutable collections internally and returns them directly, callers can mutate its state from the outside.

Dangerous shape:

```java
private final List<StudySession> sessions = new ArrayList<>();

public List<StudySession> listSessions() {
    return sessions;
}
```

A caller can do:

```java
service.listSessions().clear();
```

If that clears the internal list, your class has leaked its state.

Safer shape:

```java
public List<StudySession> listSessions() {
    return List.copyOf(sessions);
}
```

`List.copyOf(...)` creates an unmodifiable copy.

Similarly:

```java
Set.copyOf(tags)
```

Important distinction:

```text
Collection immutability means the list/set cannot be changed.
Object immutability means the objects inside cannot be changed.
```

An unmodifiable `List<StudySession>` prevents adding/removing sessions through the list. If `StudySession` itself is mutable, the contained objects can still change through their own methods.

That is fine when intentional. Just know which kind of immutability you have.

## Normalized Topic Lookup

Day 2 normalized tags. Day 3 needs a consistent topic lookup rule.

A user might type:

```text
Java
java
 JAVA 
```

You need to decide whether those represent the same topic. For this app, they probably should.

One common approach:

```text
Topic keeps the display name.
Repository or service stores a normalized lookup key.
```

Example concept:

```text
display name: "Java"
lookup key:   "java"
```

The lookup key can be produced by a small private helper near the service or repository.

Do not push lookup concerns into every caller. If one code path lowercases and another does not, duplicate detection will become inconsistent.

## Where Duplicate Topic Logic Belongs

`Topic` can reject blank names. It cannot reject duplicate names globally.

This belongs in service/repository behavior:

```text
addTopic("Java") succeeds
addTopic("java") fails because normalized name already exists
```

You can model the failure with an unchecked exception for now:

```text
IllegalArgumentException
```

Later, the CLI will catch expected user errors and print friendly messages.

Do not overbuild custom exception hierarchies on Day 3 unless a simple exception makes the tests unclear.

## Adding A Session

Adding a session is a cross-object use case.

The service receives raw-ish app inputs:

```text
topicName
minutes
notes
raw tag strings
```

The service should:

```text
find the topic
reject missing topic
convert raw tag strings into Tag values
construct StudySession
store the session
return the created session
```

This keeps domain constructors responsible for domain invariants while the service coordinates lookup and storage.

A service method might eventually look conceptually like:

```java
StudySession addSession(String topicName, int minutes, String notes, Set<String> tags)
```

Inside that method, raw strings become domain values:

```text
String -> Tag
```

Keep that conversion in application code, not in the repository.

## Repository Contract Shape

Start small. The repository interface should only contain what the service needs today.

Possible operations:

```text
saveTopic
findTopicByName
saveSession
listSessions
listSessionsForTopic
```

Do not add methods for future JSON details.

Avoid:

```text
flush
connect
serialize
getInternalMap
```

Those are implementation details, not Day 3 use cases.

The repository boundary should describe app storage needs, not how storage works.

## In-Memory Repository

The in-memory repository can use mutable collections internally.

That is fine:

```text
HashMap for topic lookup
ArrayList for session insertion order
```

The key rule:

```text
Mutable inside is allowed.
Mutable leakage outside is not.
```

So internal methods can add to an `ArrayList`, but public list methods should return copies.

## Streams Versus Loops

Day 3 asks you to use one stream and one loop where each improves readability.

Streams are good for collection transformations:

```text
filter sessions by topic
map strings to tags
collect results
```

Loops are good when logic has named decisions or multiple steps:

```text
validate duplicate topic
walk through commands
build a result with branching
```

Do not use a stream to look sophisticated. Use it when it makes the operation read like a pipeline.

Reasonable stream use:

```java
sessions.stream()
        .filter(session -> session.topic().equals(topic))
        .toList()
```

Reasonable loop use:

```java
for (String rawTag : rawTags) {
    tags.add(new Tag(rawTag));
}
```

Either can be correct. The senior habit is choosing the clearer one for the specific case.

## Testing Strategy

Day 3 tests should use real objects. Avoid Mockito.

Good test layers:

```text
StudyLogServiceTest               service use cases
InMemoryStudyLogRepositoryTest    storage behavior and defensive copies
```

You do not need a mock repository today. An in-memory repository is already fast and simple.

Start with service behavior:

```text
adding a topic stores it
adding a duplicate topic fails
adding a session for an existing topic works
adding a session for a missing topic fails
listing by topic filters correctly
```

Then repository behavior:

```text
list methods return defensive copies
topic lookup uses normalized names
session insertion order is preserved if you promise ordering
```

If a test needs a giant setup, pause. The service may be doing too much, or the test may be trying to verify too many behaviors at once.

## Suggested TDD Sequence

Use small steps.

### Step 1: Add Topic Through Service

Write a service test first:

```text
addTopic stores and returns a Topic
```

Then create the minimum service and repository shape.

### Step 2: Reject Duplicate Topics

Write:

```text
addTopic rejects duplicate normalized names
```

This teaches `Map` lookup and normalized keys.

### Step 3: Add Session For Existing Topic

Write:

```text
addSession stores a session for an existing topic
```

This teaches service coordination:

```text
topic lookup
tag conversion
session construction
session storage
```

### Step 4: Reject Missing Topic

Write:

```text
addSession rejects missing topic
```

This is service-level validation, not domain validation.

### Step 5: List Sessions

Write:

```text
listSessions returns stored sessions
listSessionsForTopic returns only matching sessions
```

This teaches `List<StudySession>` and filtering.

### Step 6: Defensive Copy Test

Write:

```text
mutating returned list does not mutate repository state
```

This is the Java collection hazard Day 3 wants you to learn.

## Common Design Questions

### Should the service create IDs?

Maybe, but keep it simple for now.

If your domain objects already create their own IDs, the service can call the constructor and accept that behavior.

Later, if deterministic IDs matter for persistence or tests, you can introduce an ID generator. Do not add that abstraction before it solves a real problem.

### Should the repository enforce duplicate topics?

Prefer the service for user-facing business rules.

The repository can support lookup and storage. The service decides:

```text
if topic exists, reject duplicate
otherwise save topic
```

This keeps business behavior visible in the use case.

### Should repository methods return Optional?

For lookup where absence is normal, `Optional<Topic>` can be reasonable:

```java
Optional<Topic> findTopicByName(String name)
```

Do not use `Optional` as a field. As a return value, it can communicate:

```text
the topic might not exist
```

If you have not used `Optional` yet, a nullable internal helper may be simpler while learning. But `Optional` is idiomatic for find-style methods when used carefully.

### Should tags be Set<String> or Set<Tag>?

At the service boundary, raw input may be:

```text
Set<String>
```

Inside the domain, prefer:

```text
Set<Tag>
```

That keeps normalization and validation in one place.

## What Not To Build Today

Do not build:

```text
JSON persistence
CLI parsing
Guice modules
SQLite
HTTP APIs
advanced command framework
generic validation framework
abstract base repository
```

Day 3 is already teaching enough:

```text
collections
generics
service methods
repository boundary
defensive copies
lookup rules
```

Keep the scope tight.

## Day 3 Definition Of Done

You are done when:

```text
StudyLogService exists and has focused use-case methods.
StudyLogRepository exists as a small storage boundary.
InMemoryStudyLogRepository stores topics and sessions in collections.
Duplicate topics are rejected.
Sessions cannot be added for missing topics.
Sessions can be listed.
Sessions can be filtered by topic.
Returned collections cannot mutate internal state.
Tests cover the important service and repository behavior.
```

You should be able to explain:

```text
why List is not ArrayList in public method signatures
why Set is a good fit for tags
why Map is a good fit for topic lookup
what a defensive copy protects
why the service depends on the repository interface
why the domain package does not know about the service package
```

## Self-Check Questions

Before moving to Day 4, answer these:

```text
Which class owns topic duplicate detection?
Which class owns topic name validation?
Which class owns tag normalization?
Which class owns storage details?
Can a caller mutate repository state through a returned list?
If JSON storage replaces memory later, which class should change?
```

If the answer to the last question is "the service," revisit the repository boundary. The service should keep its use-case logic while the storage implementation changes.

## Reflection

Write a short note:

```text
Where did Java collections feel stricter than JavaScript arrays and objects?
Which generic type helped clarify intent?
Where did you choose a loop instead of a stream, and why?
Where did you choose a stream instead of a loop, and why?
What mutable state did you protect with a defensive copy?
```

Day 3 is the bridge from "I have domain objects" to "I have an application core." Keep the code boring, explicit, and easy to test. That is the point.
