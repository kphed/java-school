# Day 2 Guide: Domain Modeling, Records, Classes, Enums, and Validation

This guide is the fast path for Day 2. It explains the Java concepts you need before building the first StudyLog domain model.

Day 1 was about the Java/Maven feedback loop. Day 2 is about using Java's type system to make invalid states harder to create.

The key mental shift:

```text
Do not let random strings and ints flow through the whole app.
Create small domain types that name the concepts and protect their rules.
```

## Day 2 Goal

Create the first domain model for:

```text
TopicId
Topic
StudySessionId
StudySession
SessionStatus
Tag
```

Suggested rules:

```text
Topic names cannot be blank.
Study session duration must be positive.
Notes may be empty but not null.
Tags are normalized to lowercase.
A session belongs to exactly one topic.
```

You are not building persistence, CLI routing, Guice, or summaries today. Keep the domain independent.

## What "Domain" Means

The domain is the core business model of the app.

For StudyLog, the domain answers questions like:

```text
What is a topic?
What is a study session?
What makes a topic valid?
What makes a session valid?
What statuses can a session have?
How should tags behave?
```

The domain should not care about:

```text
console printing
command-line parsing
JSON
files
Maven
Guice
database storage
HTTP
```

If you can explain a type without mentioning the CLI or JSON, it probably belongs in the domain.

## Suggested Package Layout

Create a domain package:

```text
src/main/java/com/example/studylog/domain
```

Files might eventually look like:

```text
src/main/java/com/example/studylog/domain/Topic.java
src/main/java/com/example/studylog/domain/TopicId.java
src/main/java/com/example/studylog/domain/StudySession.java
src/main/java/com/example/studylog/domain/StudySessionId.java
src/main/java/com/example/studylog/domain/SessionStatus.java
src/main/java/com/example/studylog/domain/Tag.java
```

Each file in that directory should start with:

```java
package com.example.studylog.domain;
```

The package is the folder path under `src/main/java`, not the class name.

So:

```text
com/example/studylog/domain/Topic.java
```

uses:

```java
package com.example.studylog.domain;
```

not:

```java
package com.example.studylog.domain.Topic;
```

## Test Package Layout

Tests should mirror the package:

```text
src/test/java/com/example/studylog/domain/TopicTest.java
src/test/java/com/example/studylog/domain/TagTest.java
src/test/java/com/example/studylog/domain/StudySessionTest.java
```

Each test file should start with:

```java
package com.example.studylog.domain;
```

Keeping tests in the same package lets them access package-private classes and methods if needed, while still living under `src/test/java`.

## Record, Class, Or Enum?

Day 2 is mostly about choosing the right kind of Java type.

Use this simple decision guide:

```text
Small immutable data/value type       record
Closed list of allowed values         enum
Object with more behavior/control     class
```

For StudyLog:

```text
TopicId          likely record
StudySessionId   likely record
Tag              likely record
SessionStatus    enum
Topic            record or class
StudySession     record or class
```

There is no single perfect answer for `Topic` and `StudySession` yet. If they are mostly immutable data plus validation, records are reasonable. If they start gaining lifecycle behavior later, classes may become clearer.

The goal is not to guess the final design. The goal is to make today's model simple and correct.

## Records

A record is a concise way to define an immutable data carrier.

Conceptual shape:

```java
public record TopicId(String value) {
}
```

That gives you:

```text
a private final field
a constructor
an accessor named value()
equals(...)
hashCode()
toString()
```

A record is good when:

- the object is mostly data
- values should be immutable
- value equality is desired
- the fields define the object's identity

Examples that often fit records:

```text
TopicId
StudySessionId
Tag
```

## Record Accessors

Record accessors do not use JavaBean `get...` names by default.

For:

```java
record TopicId(String value) {}
```

the accessor is:

```text
value()
```

not:

```text
getValue()
```

This may feel unusual coming from JavaScript or older Java examples, but it is idiomatic for records.

## Compact Constructors

Records can validate or normalize input in a compact constructor.

Conceptual shape:

```java
public record Tag(String name) {
    public Tag {
        // validate and normalize name here
    }
}
```

You do not repeat the parameter list in a compact constructor.

Use compact constructors for rules like:

```text
name must not be null
name must not be blank
name should be normalized to lowercase
```

Important: records are immutable after construction, so construction is the right moment to enforce invariants.

## Classes

A class is more flexible than a record.

Use a class when you need:

- controlled construction beyond simple components
- mutable lifecycle
- behavior that changes internal state
- identity equality instead of value equality
- inheritance, though that is not needed now
- more complex invariants

For this course, avoid mutable classes unless there is a clear need.

Many beginner Java projects overuse setters. Do not add setters by default. Setters make it easier to create valid objects and then mutate them into invalid ones.

## Enums

An enum defines a closed set of named values.

Conceptual shape:

```java
public enum SessionStatus {
    PLANNED,
    COMPLETED
}
```

Use an enum when valid values are known and limited.

Good enum use:

```text
SessionStatus
```

Poor stringly typed version:

```text
"planned"
"completed"
"done"
"complete"
"finished"
```

With strings, every caller has to spell values correctly. With an enum, the compiler helps.

## Invariants

An invariant is a rule that should always be true for a valid object.

StudyLog examples:

```text
Topic name is not blank.
Tag name is not blank.
Tag name is normalized.
Session duration is positive.
Session notes are not null.
Session topic ID is not null.
```

A core domain design habit:

```text
Enforce invariants when the object is created.
```

That means invalid objects should not escape into the rest of the program.

## Validation Strategy

Use constructor validation for domain rules.

Good:

```text
Topic refuses blank name when constructed.
StudySession refuses non-positive duration when constructed.
Tag normalizes name when constructed.
```

Less good:

```text
Create anything, then hope service code remembers to validate later.
```

Service-level validation will still exist later, but domain invariants belong in domain types.

## Null Handling

Java has `null`, and the compiler does not protect you from it the way TypeScript with `strictNullChecks` can.

Use explicit null policy:

```text
If null is never valid, reject it immediately.
If absence is normal, model it intentionally.
```

For constructor arguments where `null` is not valid, use:

```text
Objects.requireNonNull(...)
```

This communicates:

```text
Passing null here is a programmer error.
```

For user-facing validation, you may prefer `IllegalArgumentException` with a clear message. Either way, be consistent and make the failure understandable.

## Blank Versus Empty Versus Null

These are different:

```text
null        no string object exists
""          empty string
"   "       whitespace-only string
"java"      meaningful string
```

Useful string methods:

```text
isEmpty()   true only for length 0
isBlank()   true for empty or whitespace-only
strip()     removes leading/trailing whitespace
```

For user-entered names, `isBlank()` is usually the better check.

## Normalization

Normalization means converting input into a consistent internal form.

Example:

```text
" Java " -> "java"
"JAVA"   -> "java"
"java"   -> "java"
```

Tags are a good normalization candidate.

Be careful: normalization is a design decision. Before normalizing topic names, ask whether display casing matters. You might store a display name separately from a lookup key later.

For Day 2, tags normalized to lowercase are straightforward.

## Equality In Java

Java has two major equality concepts:

```text
==          identity comparison for objects
equals      logical/value comparison
```

For primitives like `int`, `==` compares values.

For objects, `==` asks:

```text
Are these the exact same object instance?
```

`equals(...)` asks:

```text
Are these logically equal according to this class?
```

Records automatically implement value-based `equals` and `hashCode` using their components.

This is why records are useful for IDs and small value objects.

## `hashCode`

If two objects are equal according to `equals`, they must have the same `hashCode`.

This matters for hash-based collections:

```text
HashMap
HashSet
```

Records generate `hashCode` for you.

If you write a normal class and override `equals`, you almost always need to override `hashCode` too.

Day 2 advice: use records for value objects so you do not have to manually implement equality yet.

## Value Objects

A value object is defined by its value, not by its identity.

Examples:

```text
TopicId("abc")
Tag("java")
StudySessionId("123")
```

If two value objects have the same value, they should usually be equal.

Records are a natural fit for value objects.

## Entities

An entity has identity that matters across time.

Examples:

```text
Topic
StudySession
```

Two topics with the same name might or might not be the same topic depending on your design. A topic ID helps make identity explicit.

For this project, do not over-theorize entities yet. Just notice the distinction:

```text
Tag is likely a value object.
StudySession is likely an entity-like domain object because it has an ID and belongs to a topic.
```

## IDs

IDs are worth naming.

Instead of passing raw strings everywhere:

```text
String topicId
String sessionId
```

prefer named types:

```text
TopicId
StudySessionId
```

This prevents accidental substitution:

```text
passing a session ID where a topic ID is expected
```

A named ID type is a tiny cost for much clearer code.

## UUIDs

`UUID` is a standard Java type for universally unique identifiers.

Useful methods:

```text
UUID.randomUUID()
UUID.fromString(...)
uuid.toString()
```

Design question:

```text
Should the domain object generate its own ID, or should the caller pass one in?
```

For testability, passing IDs in is often simpler. Later, services can decide when to generate IDs.

Do not let ID generation distract you on Day 2. Pick a simple approach and test it.

## `Optional`

`Optional<T>` represents a value that may or may not be present.

Good use:

```text
Optional<Topic> findTopic(...)
```

Avoid by default:

```text
Optional field
Optional parameter
```

For Day 2 domain objects, you probably do not need `Optional` yet.

If notes may be empty, an empty string is enough:

```text
""
```

But notes should not be `null`.

## Exceptions For Domain Validation

For invalid constructor arguments, use unchecked exceptions.

Common choices:

```text
IllegalArgumentException
NullPointerException from Objects.requireNonNull
```

`IllegalArgumentException` means:

```text
The caller gave this method/constructor an invalid argument.
```

That fits:

```text
blank topic name
non-positive duration
blank tag
```

Keep messages clear:

```text
topic name must not be blank
duration minutes must be positive
tag name must not be blank
```

Do not create a custom exception hierarchy yet. It is unnecessary for Day 2.

## Immutability

Immutable objects cannot be changed after construction.

Benefits:

- easier to reason about
- safer to share
- less defensive copying
- fewer invalid state transitions
- simpler tests

Records are shallowly immutable:

```text
record fields are final
```

But if a record contains a mutable object, that object can still mutate. For collections, use defensive copies:

```text
List.copyOf(...)
Set.copyOf(...)
```

This becomes more important when `StudySession` has tags.

## Collections In Domain Objects

If a domain object stores a collection, protect it.

Bad idea:

```text
store caller's mutable set directly
```

Better idea:

```text
store an unmodifiable copy
```

Use:

```text
Set.copyOf(tags)
List.copyOf(items)
```

Also decide whether empty collections are allowed.

For tags, an empty set is probably fine. A `null` set should not be.

## Suggested Type Design

Use this as a starting point, not a command.

```text
TopicId
  record wrapping a UUID or String
  rejects null value

StudySessionId
  record wrapping a UUID or String
  rejects null value

Tag
  record wrapping a String
  rejects null/blank
  strips surrounding whitespace
  normalizes lowercase

SessionStatus
  enum with planned/completed values

Topic
  record or class
  has TopicId and name
  rejects null ID
  rejects blank name

StudySession
  record or class
  has StudySessionId, TopicId, duration, notes, tags, status
  rejects null ID/topic/status/tags/notes
  rejects non-positive duration
  stores defensive copy of tags
```

If this feels like a lot, start with `TopicId`, `Topic`, and `Tag`. Add `StudySession` after those tests pass.

## TDD Plan For Day 2

Use one small behavior at a time.

Recommended first tests:

```text
Topic rejects blank name.
Tag normalizes mixed-case input.
StudySession rejects non-positive duration.
```

Then add:

```text
Topic rejects null ID.
Tag rejects blank name.
StudySession rejects null notes.
StudySession stores tags defensively.
Two TopicId values with the same value are equal.
```

Do not write all production code first. Pick one test, make it fail, make it pass, then refactor.

## Test Naming

Prefer behavior names:

```text
rejectsBlankTopicName
rejectsWhitespaceOnlyTopicName
normalizesTagNameToLowercase
rejectsNonPositiveDuration
topicIdsWithSameValueAreEqual
```

Avoid:

```text
testTopic
testConstructor
testValidation
```

Good names become documentation.

## What To Assert

For validation:

```text
assertThrows(...)
```

For equality:

```text
assertEquals(...)
assertNotEquals(...)
```

For normalized values:

```text
assertEquals("java", tag.name())
```

For collections:

```text
assertEquals(expectedTags, session.tags())
```

If you later add AssertJ, assertions can become more expressive. JUnit assertions are enough for Day 2 if you want to keep dependencies minimal.

## Common Mistakes

### Making Everything A String

This is easy but weak:

```text
String topicId
String sessionId
String tag
String status
```

Named types make invalid substitutions harder.

### Adding Setters

Avoid setters by default.

Ask:

```text
Does this object actually need to change after construction?
```

For Day 2, probably not.

### Making Everything Public

Classes that are part of the domain API may be public. Helpers should not be public unless necessary.

Public API is a commitment.

### Over-Abstracting

Do not create interfaces for `Topic`, `Tag`, or `StudySession`.

These are domain types, not swappable behavior boundaries.

Interfaces become useful around repositories and services later.

### Centralizing Validation Too Early

Do not immediately create `ValidationUtils`.

If `Topic` and `Tag` both reject blanks, that does not automatically mean they share one abstraction. Their rules may diverge.

Keep validation close to the concept until duplication becomes meaningful.

### Confusing Blank And Null

Always test both when they matter.

```text
null
""
"   "
```

These are different inputs.

## SOLID In Day 2

Day 2 mostly practices Single Responsibility Principle.

Each domain type should protect its own rules:

```text
Topic protects topic rules.
Tag protects tag rules.
StudySession protects session rules.
SessionStatus defines allowed statuses.
```

Dependency Inversion is not the focus yet. Do not add interfaces just to be SOLID.

Good SOLID today:

```text
small types with clear responsibilities
validation near the invariant
no persistence or CLI details in domain
```

Bad SOLID today:

```text
interfaces for every domain type
abstract base classes
generic validation framework
domain objects that know about JSON or commands
```

## Relationship To Day 1

Day 1 had:

```text
App
usage text
main
tests
```

Day 2 should add domain concepts without making `App` smarter.

Do not wire the domain into the CLI yet unless you are experimenting. It is fine for Day 2 to be mostly domain classes and tests.

The app does not need to become useful to an end user today. The domain model needs to become correct.

## Minimal Completion Checklist

You are done with Day 2 when:

- Domain classes live under `com.example.studylog.domain`.
- Domain tests live under matching test package.
- Topic names cannot be blank.
- Durations cannot be non-positive.
- Notes cannot be null.
- Tags normalize consistently.
- Session status is an enum.
- Value object equality is tested.
- `mvn test` passes.
- You can explain which types are records, classes, and enums.

## What You Should Be Able To Explain

Before moving to Day 3, explain these out loud:

1. What a record gives you.
2. What a record does not give you.
3. Why `SessionStatus` is better as an enum than a string.
4. Why `==` is usually wrong for object equality.
5. Why constructor validation matters.
6. Why `null`, empty, and blank are different.
7. Why domain types should not know about the CLI.
8. Why `TopicId` is better than a raw string.
9. Why setters are not the default.
10. Why SOLID does not mean making every type an interface.

## References

- Records: https://docs.oracle.com/en/java/javase/21/language/records.html
- Enum types: https://docs.oracle.com/javase/tutorial/java/javaOO/enum.html
- `String`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html
- `Objects`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Objects.html
- `UUID`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/UUID.html
- `Optional`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html
- JUnit 5 assertions: https://docs.junit.org/current/user-guide/#writing-tests-assertions
- Library methods guide: LIBRARY_METHODS.md
- TDD guide: TDD.md
