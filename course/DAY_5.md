# Day 5: File Persistence With Jackson

## Goal

Persist topics and sessions to a JSON file.

Today you introduce a real external boundary: the file system. The key lesson is to keep storage concerns out of the domain while still preserving domain validation when data is loaded.

## Application Thread

Day 5 gives the final app memory across runs. The JSON repository should implement the same `StudyLogRepository` contract used by the service on Day 3, so the rest of the app does not care whether data came from memory or a file.

Any DTOs introduced today should exist only to describe the saved file format and safely reconstruct domain objects. Do not create storage-only classes that have no relationship to persisted StudyLog state. The saved JSON should represent the concepts the final app needs: topics, sessions, IDs, tags, notes, duration, status, and eventually timestamps.

## What You Should Understand By The End

- Why persistence is a boundary.
- Why DTOs can protect domain design.
- How `Path` and `Files` replace older file APIs for most modern Java code.
- How to handle missing files and corrupt files differently.
- How Jackson maps Java objects to JSON and back.
- Why I/O exceptions should be translated at the storage boundary.

## Read These First

- `Path` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Path.html
- `Files` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html
- Java tutorial on file I/O: https://docs.oracle.com/javase/tutorial/essential/io/file.html
- Jackson Databind README: https://github.com/FasterXML/jackson-databind
- Jackson ObjectMapper Javadocs: https://javadoc.io/doc/com.fasterxml.jackson.core/jackson-databind/latest/com/fasterxml/jackson/databind/ObjectMapper.html
- JUnit 5 temporary directory extension: https://docs.junit.org/current/user-guide/#writing-tests-built-in-extensions-TempDirectory

## Build Target

Add a JSON-backed repository that:

- Loads existing data if the file exists.
- Starts empty if the file does not exist.
- Saves data after mutating operations.
- Fails clearly if the JSON is corrupt.
- Does not bypass domain validation while loading.

Purpose check for likely new types:

- `JsonStudyLogRepository` is the production storage implementation for the CLI app.
- DTO classes represent the stable JSON file shape, not alternate domain models.
- Storage exceptions translate file/Jackson failures into errors the app layer can handle.

## Design Constraints

- The domain package should not import Jackson.
- The domain package should not import `Files`.
- The storage package may depend on Jackson and file APIs.
- The service layer should continue depending on a repository interface.
- Tests should use temporary directories.

## Best Practices

- Use `Path`, not raw string paths, inside storage code.
- Treat missing files as a normal first-run condition.
- Treat corrupt JSON as an application error.
- Avoid shaping your domain around Jackson annotations too early.
- Use DTOs if serialization starts making domain objects awkward.
- Keep file format stable and boring.
- Make storage exceptions meaningful at the application level.

## SOLID Focus

Dependency Inversion Principle is concrete today. The service should depend on a storage abstraction, while JSON file storage is one low-level implementation.

Single Responsibility Principle matters too: JSON serialization belongs in storage code, not domain objects. If the domain starts changing mainly to satisfy Jackson, the boundary is leaking.

## Hints

- Jackson can serialize simple Java structures easily, but domain constructors and invariants may make direct serialization more complex.
- DTOs are allowed to be plain data carriers because their job is transport/storage shape, not business behavior.
- Loading from disk should reconstruct domain objects through their normal validation path.
- A test with `@TempDir` can create isolated files without touching real user data.
- Think about whether the repository saves after every mutation or whether the service controls saving. Pick one policy and keep it consistent.

## Exercises

1. Decide whether to serialize domain objects directly or use DTOs.
2. Add a JSON repository implementation.
3. Load empty state when the file is absent.
4. Save topics and sessions.
5. Reload saved data into a fresh repository instance.
6. Handle corrupt JSON with a clear storage-level exception.
7. Ensure invalid saved data cannot create invalid domain objects silently.

## Testing Guidance

Persistence tests should touch the file system, but only in temporary directories.

Test categories:

- Missing file starts empty.
- Save then reload preserves data.
- Corrupt JSON fails clearly.
- Invalid JSON data fails through domain validation or storage translation.
- Domain package remains free of Jackson imports.

You can inspect the generated JSON manually, but tests should prove behavior.

## Common Traps

- Writing tests that depend on a hardcoded path in your home directory.
- Swallowing `IOException`.
- Letting Jackson create partially valid domain objects.
- Adding Jackson annotations to every domain type before you know they are needed.
- Treating corrupt JSON the same as a missing file.
- Making storage code print directly to the console.

## Self-Check

Answer these before moving on:

- Why is missing data different from corrupt data?
- What is a DTO?
- Why should domain validation still run when loading from disk?
- What package should know about Jackson?
- What package should know about `Path`?
- How does `@TempDir` improve tests?

## Reflection

Write a short note:

- Did persistence pressure you to change the domain?
- If yes, was that change domain-driven or tool-driven?
- What would change if JSON were replaced by SQLite?
