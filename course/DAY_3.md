# Day 3: Collections, Generics, and Service Methods

## Goal

Create an in-memory service that can add topics, add sessions, list sessions, and filter sessions by topic.

Today you move from isolated value objects to use cases and collection-backed state.

## Application Thread

Day 2 gave the app its vocabulary: `Topic`, `Tag`, `StudySession`, IDs, and status. Day 3 makes those types useful by putting them behind real StudyLog use cases. `StudyLogService` becomes the application API that the CLI, persistence, reporting, and tests will keep using for the rest of the course.

`StudyLogRepository` is not an abstract exercise. It exists because the app starts with in-memory storage today and moves to JSON storage on Day 5. `InMemoryStudyLogRepository` gives you fast tests and a simple first implementation, while the repository interface preserves the service contract when storage changes later.

## What You Should Understand By The End

- Why Java separates `List`, `Set`, and `Map`.
- Why method signatures often use interfaces instead of concrete implementations.
- How generics communicate element types.
- Why returning internal mutable collections is risky.
- When a loop is clearer than a stream.
- Where service logic belongs versus domain validation.

## Read These First

- Java Collections Framework overview: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/doc-files/coll-overview.html
- Collections Framework reference: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/doc-files/coll-reference.html
- `List` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html
- `Set` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Set.html
- `Map` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Map.html
- Java tutorial on generics: https://docs.oracle.com/javase/tutorial/java/generics/
- Stream API package docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html

## Build Target

Add a service and repository boundary:

- `StudyLogService`
- `StudyLogRepository`
- `InMemoryStudyLogRepository`

Each type should have a job in the final app:

- `StudyLogService` coordinates user-visible operations like adding topics and sessions.
- `StudyLogRepository` describes the storage operations those use cases need.
- `InMemoryStudyLogRepository` supports learning, fast tests, and temporary app state before file persistence exists.

Suggested behavior:

- Add a topic.
- Reject duplicate topics.
- Add a session to an existing topic.
- Reject sessions for missing topics.
- Convert raw tag input into `Tag` values before storing a session.
- List all sessions.
- List sessions for a topic.

## Design Constraints

- The service should express use cases.
- The repository should hide storage details.
- The in-memory repository is allowed to use mutable collections internally.
- Public methods should not expose mutable internal collections.
- The domain package should not depend on the service package.

## Best Practices

- Use `List` in a return type if callers need ordered results.
- Use `Set` when duplicates should not matter.
- Use `Map` when lookup by key is the main operation.
- Use `ArrayList`, `HashSet`, and `HashMap` only where you are constructing a concrete collection.
- Return defensive copies from public methods.
- Prefer `List.copyOf` and `Set.copyOf` when you want an unmodifiable copy.
- Do not introduce an interface unless it marks a real boundary or gives tests/design meaningful flexibility.

## SOLID Focus

Dependency Inversion Principle appears when you introduce `StudyLogRepository`. The service should depend on the repository boundary, not on a specific in-memory storage detail.

Interface Segregation Principle also matters: keep the repository interface small. Do not add methods just because a future storage implementation might someday need them.

## Hints

- A repository interface is useful here because JSON storage will replace or supplement in-memory storage later.
- Normalize topic lookup consistently. If one path lowercases names and another path does not, duplicate handling will become buggy.
- A duplicate topic is likely a domain or service-level user error, not an I/O failure.
- If a method returns a collection, ask: "Can the caller mutate my internal state through this?"
- Streams are good for filtering and mapping. Loops are often better for multi-step logic with named decisions.

## Exercises

1. Add a repository boundary.
2. Store topics by normalized name.
3. Store sessions by ID or in insertion order.
4. Add a service method for creating topics.
5. Add a service method for creating sessions.
6. Add methods for listing all sessions and sessions by topic.
7. Make returned collections safe from external mutation.
8. Use one stream where it improves readability.
9. Use one loop where it improves readability.

## Testing Guidance

Service tests should use real in-memory objects. Avoid Mockito today.

Test categories:

- Adding a topic stores it.
- Adding a duplicate topic fails.
- Adding a session for an existing topic works.
- Adding a session for a missing topic fails.
- Listing by topic filters correctly.
- Mutating a returned list does not mutate repository state.

The last test is important. It teaches a Java-specific collection hazard.

## Common Traps

- Returning the exact internal `ArrayList`.
- Using `List` when lookup by name dominates.
- Using a stream for logic that becomes harder to read.
- Creating interfaces for every class.
- Letting the repository decide business rules that belong in the service.
- Letting the service bypass domain constructors.

## Self-Check

Answer these before moving on:

- Why should public methods return `List` instead of `ArrayList`?
- What does `List<StudySession>` communicate?
- What is a defensive copy?
- What is the difference between collection immutability and object immutability?
- Which use case belongs in the service?
- Which invariant belongs in the domain?

## Reflection

Write a short note:

- Which collection choice mattered most?
- Did generics feel more or less powerful than TypeScript generics?
- Where did explicit Java types make a bug easier to spot?
