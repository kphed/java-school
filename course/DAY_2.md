# Day 2: Domain Modeling With Records, Classes, Enums, and Validation

## Goal

Model the core StudyLog domain. Today you start using Java's type system to make invalid states harder to represent.

The domain is the part of the application that should make sense even if the CLI, JSON storage, and Guice disappear.

## Application Thread

Day 2 gives the final app its core vocabulary. Every domain type should model something the StudyLog app will store, validate, display, or summarize later.

These types are not isolated Java exercises. `Topic` and `Tag` support organizing study work. `StudySession` records what happened or what is planned. IDs let storage and services refer to specific objects without relying on display names. `SessionStatus` lets later reporting distinguish planned work from completed work.

## What You Should Understand By The End

- When a record is a good fit.
- When a class is a better fit than a record.
- How enums model a closed set of values.
- Why constructors are a natural place for validation.
- How Java object equality differs from JavaScript object equality.
- Why `null` needs explicit discipline in Java.

## Read These First
 
Short on time? Read the focused Day 2 guide first: [Day 2 Guide](../guides/DAY_2.md).

- Java language updates for records: https://docs.oracle.com/en/java/javase/21/language/records.html
- Java tutorial on enum types: https://docs.oracle.com/javase/tutorial/java/javaOO/enum.html
- `Objects` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Objects.html
- `String` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html
- `UUID` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/UUID.html
- `Optional` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html
- JUnit 5 assertions: https://docs.junit.org/current/user-guide/#writing-tests-assertions
- AssertJ documentation: https://assertj.github.io/doc/

## Build Target

Create the first domain model for:

- `TopicId`
- `Topic`
- `StudySessionId`
- `StudySession`
- `SessionStatus`
- `Tag`

Each type should have a job in the final app:

- `TopicId` identifies a topic across service calls and persisted data.
- `Topic` protects topic-name rules before a topic can be stored.
- `StudySessionId` identifies an individual study session.
- `StudySession` captures the topic, duration, notes, tags, and status that later commands and summaries use.
- `SessionStatus` represents the closed set of session states the app can report on.
- `Tag` protects tag normalization so sessions do not store raw, inconsistent strings.

Suggested rules:

- Topic names cannot be blank.
- Study session duration must be positive.
- Notes may be empty but not null.
- Tags are normalized to lowercase.
- A session belongs to exactly one topic.

## Design Constraints

- Domain classes should not print to the console.
- Domain classes should not know about JSON.
- Domain classes should not know about Maven, files, Guice, or the CLI.
- Validation should happen before an invalid object can escape into the rest of the app.

## Best Practices

- Use records for small immutable value objects.
- Use classes when you need more control over invariants, behavior, or lifecycle.
- Use enums when the set of values is known and should not be open-ended.
- Prefer explicit validation over hoping callers behave.
- Avoid storing raw strings everywhere when a named type would clarify meaning.
- Do not use `Optional` as a field type in this course. Use it for return values when absence is a normal result.
- Prefer clear exception messages for invalid constructor arguments.

## SOLID Focus

Single Responsibility Principle applies to domain types. A `Topic` should protect topic rules. A `Tag` should protect tag rules. A `StudySession` should protect session rules.

Do not create a generic validation utility just because several classes validate strings. First notice whether the rules are truly the same. SOLID favors clear responsibility, not premature centralization.

## Hints

- A record gives you constructor parameters, fields, accessors, `equals`, `hashCode`, and `toString`.
- A compact constructor can validate and normalize record components.
- `String.isBlank()` is different from checking only length.
- `Objects.requireNonNull` is a good signal that `null` is a programmer error.
- Think about whether IDs should be generated inside domain objects or passed in from the outside. Passing them in is often easier to test.
- If two concepts are both strings but cannot be substituted safely, consider separate value types.

## Exercises

1. Decide which domain types should be records.
2. Decide which domain type should be an enum.
3. Add validation to prevent blank topic names.
4. Add validation to prevent non-positive durations.
5. Normalize tags.
6. Compare two value objects with identical values.
7. Compare two normal class instances if you created any.
8. Write down the equality difference you observe.

## Testing Guidance

Write focused domain tests. They should not use mocks, files, or the CLI.

Test categories:

- Valid construction.
- Invalid construction.
- Normalization.
- Equality.
- Edge cases such as whitespace-only names.

Good test assertions should read like behavior:

- A blank topic name is rejected.
- A tag with mixed case is normalized.
- Two IDs with the same underlying value compare equal if they are records.

## Common Traps

- Letting blank strings into the domain because they are not `null`.
- Using raw strings for everything.
- Adding setters before there is a real need for mutation.
- Making everything public.
- Treating records as "just less typing" instead of immutable value carriers.
- Forgetting that `==` checks object identity for reference types.

## Self-Check

Answer these before moving on:

- What does a record generate for you?
- What does a record not solve for you?
- Why is `==` usually wrong for comparing objects?
- What is a compact constructor?
- Why are enums better than strings for status?
- Where should domain validation live?

## Reflection

Write a short note:

- Which invalid states did the compiler help you prevent?
- Which invalid states still required runtime validation?
- Where did Java feel more explicit than TypeScript?
