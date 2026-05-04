# Day 5 Guide: File Persistence With Jackson

This guide is the fast path for Day 5. Day 3 gave you a repository boundary. Day 4 gave the app a CLI boundary. Day 5 gives the app memory across separate command-line runs.

The key mental shift:

```text
Persistence is an external boundary.
Storage code can know about files and JSON.
Domain objects should still protect domain rules.
```

Today you are not building Guice, reports, SQLite, migrations, or a complete file-format strategy. You are building the first durable repository implementation behind the same `StudyLogRepository` contract your service already uses.

## Day 5 Goal

Create a JSON-backed repository that can:

```text
start empty when the file is missing
save topics
save sessions
reload saved topics and sessions
fail clearly on corrupt JSON
avoid bypassing domain validation
```

Suggested new types:

```text
JsonStudyLogRepository
StorageException
small storage DTOs, if needed
```

Each type should have a purpose in the final app:

```text
JsonStudyLogRepository   durable storage implementation
StorageException         storage-boundary failure signal
DTO classes              JSON file shape, not business logic
```

The important design target:

```text
StudyLogService should not care whether storage is in-memory or JSON.
```

If switching from `InMemoryStudyLogRepository` to `JsonStudyLogRepository` forces service or domain rewrites, the storage boundary is leaking.

## Suggested Package Layout

Keep the existing packages:

```text
src/main/java/com/example/studylog/domain
src/main/java/com/example/studylog/application
src/main/java/com/example/studylog/storage
src/main/java/com/example/studylog/cli
```

Add JSON storage under the storage package:

```text
src/main/java/com/example/studylog/storage/JsonStudyLogRepository.java
src/main/java/com/example/studylog/storage/StorageException.java
```

If you use DTOs, keep them close to the JSON repository:

```text
src/main/java/com/example/studylog/storage/StudyLogData.java
src/main/java/com/example/studylog/storage/TopicData.java
src/main/java/com/example/studylog/storage/StudySessionData.java
```

or nested/private if they are only used by `JsonStudyLogRepository`.

Tests should mirror storage:

```text
src/test/java/com/example/studylog/storage/JsonStudyLogRepositoryTest.java
```

Dependency direction should remain:

```text
domain       knows domain rules only
application  depends on repository boundary
storage      implements repository boundary and may know JSON/files
cli          depends on application
App          wires concrete implementations
```

The domain package should not import Jackson. The service package should not import `Path`, `Files`, or `ObjectMapper`.

## Why Persistence Is A Boundary

The file system is outside your Java object graph.

It can fail for reasons your domain does not control:

```text
file missing
directory missing
permission denied
invalid JSON
partial writes
wrong file shape
old file format
```

Those are storage concerns.

The domain should still answer:

```text
What makes a topic valid?
What makes a session valid?
What makes a tag valid?
What states can a session have?
```

The storage layer answers:

```text
Where is the JSON file?
How do we read it?
How do we write it?
How do we convert JSON data into domain objects?
What do we do if the file is corrupt?
```

## Missing File Versus Corrupt File

These are different cases.

Missing file:

```text
normal first run
repository starts empty
```

Corrupt file:

```text
existing state cannot be trusted
repository should fail clearly
```

Do not treat corrupt JSON as "empty data." That can hide data loss.

Good behavior:

```text
missing studylog.json -> empty repository
invalid studylog.json -> StorageException
```

This distinction is one of the main Day 5 lessons.

## Path And Files

Prefer modern Java file APIs:

```text
Path
Files
```

Instead of passing raw string paths everywhere, pass a `Path` into the repository:

```java
Path dataFile
```

Conceptually:

```text
Path      names a file-system location
Files     reads/writes/checks that location
```

Common operations:

```text
Files.exists(path)
Files.createDirectories(path.getParent())
Files.readString(path)
Files.writeString(path, contents)
```

Jackson can also read and write directly from files/paths depending on the method you choose. Keep the exact mechanics simple and test the behavior.

## Adding Jackson

Jackson is a JSON serialization library.

The main class you will use is:

```text
ObjectMapper
```

You will likely add a Maven dependency for:

```text
jackson-databind
```

Practical rule:

```text
storage code may import Jackson
domain code should not import Jackson
```

Avoid adding Jackson annotations to domain classes as the first move. It may work briefly, but it couples your business model to your file format.

## ObjectMapper Mental Model

`ObjectMapper` converts between Java objects and JSON.

Conceptually:

```text
Java object -> JSON text
JSON text   -> Java object
```

Examples of the kind of work it performs:

```text
writeValue(...)
readValue(...)
```

For simple DTOs, Jackson is comfortable. For rich domain objects with constructors, records, validation, UUIDs, sets, and nested types, direct serialization may become awkward.

That is why DTOs are worth considering.

## DTOs

DTO means Data Transfer Object.

In Day 5, a DTO represents the JSON file shape.

It is allowed to be boring:

```text
fields
getters/setters or records
no business behavior
no domain decisions
```

A DTO is not a second domain model. It is a storage shape.

For example:

```text
StudyLogData
  topics
  sessions

TopicData
  id
  name

StudySessionData
  id
  topicId
  minutes
  notes
  tags
  status
```

The repository can convert:

```text
Domain -> DTO -> JSON
JSON -> DTO -> Domain
```

That last step matters. Reconstructing domain objects should go through normal domain validation. Invalid saved data should not silently create invalid domain state.

## Direct Domain Serialization Versus DTOs

You have two possible approaches.

Approach A:

```text
Serialize domain objects directly.
```

Pros:

```text
less mapping code at first
fewer classes
```

Cons:

```text
Jackson may pressure domain constructors/accessors
file shape becomes tied to domain shape
future domain refactors can break saved files
```

Approach B:

```text
Serialize DTOs and map to/from domain objects.
```

Pros:

```text
domain remains persistence-ignorant
JSON shape is explicit
loading can validate carefully
future file changes are easier to isolate
```

Cons:

```text
more mapping code
more tests needed
```

For this course, I would lean toward DTOs once direct serialization starts feeling awkward. If direct serialization works cleanly for the first pass, it is acceptable, but watch for domain code changing mainly to please Jackson.

## Repository Contract

`JsonStudyLogRepository` should implement the same interface as `InMemoryStudyLogRepository`:

```text
StudyLogRepository
```

That means the service can keep using:

```text
saveTopic
findTopicByName
listTopics
saveSession
listSessions
listSessionsForTopic
```

The JSON repository can use in-memory collections internally, just like the in-memory repository:

```text
load JSON into maps/lists
mutate maps/lists in repository methods
save JSON after mutations
```

This is a pragmatic first design. You do not need to read and write the file on every lookup.

## Save Policy

Pick one policy:

```text
save after every mutating repository method
```

or:

```text
caller explicitly flushes/saves
```

For Day 5, prefer:

```text
save after every mutation
```

That keeps the service and CLI simple:

```text
service.addTopic(...) calls repository.saveTopic(...)
repository persists the change
```

The service should not need to remember to call `flush()`.

## Loading Policy

On construction, the JSON repository can:

```text
store the path
create an ObjectMapper
load current state if the file exists
otherwise start with empty state
```

Be careful with constructors that do real I/O. It is acceptable here because this repository cannot do useful work without loading the file, but make failures clear.

One useful mental model:

```text
constructor establishes a valid repository state
repository methods operate on that state
mutating methods save that state
```

## Storage Exceptions

File I/O and JSON parsing can throw checked exceptions such as:

```text
IOException
```

Your repository interface probably does not want every method to declare checked exceptions. One simple boundary pattern is to translate storage failures into an unchecked storage exception:

```text
StorageException extends RuntimeException
```

Use it for storage-level failures:

```text
cannot read file
cannot write file
corrupt JSON
invalid saved data
```

Do not use it for ordinary domain validation failures such as blank topic names. Those are still domain/application errors.

## JSON Shape

Keep the file boring and inspectable.

Example conceptual shape:

```json
{
  "topics": [
    {
      "id": "uuid-here",
      "name": "java"
    }
  ],
  "sessions": [
    {
      "id": "uuid-here",
      "topicId": "uuid-here",
      "minutes": 45,
      "notes": "records and constructors",
      "tags": ["java", "basics"],
      "status": "PLANNED"
    }
  ]
}
```

The exact shape can differ. What matters:

```text
it represents final app concepts
it can be loaded into valid domain objects
it does not require CLI or service classes to understand JSON
```

## IDs And Relationships

Sessions belong to topics.

In memory, a `StudySession` may directly hold a `Topic`.

In JSON, you need to decide how to represent that relationship:

```text
embed the full topic in each session
store topicId in each session
store topic name in each session
```

For persistence, storing a topic ID is often clearer:

```text
topics array owns topic records
sessions array references topicId
```

Then loading can:

```text
load topics first
build a lookup by topicId
load sessions by resolving their topicId
```

This prevents repeated topic data from drifting across sessions.

## Reconstructing Domain Objects

Loading JSON should not bypass validation.

Bad direction:

```text
use reflection or setters to create invalid domain objects
```

Better direction:

```text
read DTO
validate/convert DTO fields
call domain constructors or factories
store valid domain objects
```

This may expose a real design pressure: your domain constructors currently generate IDs internally. If loading from disk needs to preserve IDs, you may need a package-private or public constructor/factory that accepts IDs deliberately.

That is a legitimate Day 5 discovery. The goal is not to avoid changing the domain. The goal is to make changes because persistence revealed a real domain need, not because Jackson demanded arbitrary setters.

## Testing With @TempDir

Persistence tests should touch the file system, but never your real data.

Use JUnit's temporary directory support:

```java
@TempDir
Path tempDir;
```

Then create a test file path:

```text
tempDir.resolve("studylog.json")
```

Each test gets isolated storage. No hardcoded home-directory paths. No cleanup scripts.

Good persistence tests are slower than pure unit tests, but still fast enough when they use tiny temp files.

## Testing Strategy

Test behavior through the repository contract.

Good test categories:

```text
missing file starts with no topics and no sessions
save topic then create fresh repository and find topic
save session then create fresh repository and list session
listSessionsForTopic works after reload
corrupt JSON throws StorageException
invalid saved data throws clearly
saved file is created after mutation
```

Avoid over-focusing on exact JSON formatting. Whitespace and field order are not the behavior users care about.

It is okay to assert important file-shape facts:

```text
file exists
top-level topics exists
top-level sessions exists
```

But do not make tests brittle around pretty-printing unless pretty JSON is a requirement.

## Suggested TDD Sequence

Use small steps.

### Step 1: Add Jackson Dependency

Add the JSON library to Maven.

Then run:

```text
mvn test
```

Before writing repository code, make sure the dependency resolves and the project still compiles.

### Step 2: Missing File Starts Empty

Write:

```text
missing file starts empty
```

Use `@TempDir`.

Create a path that does not exist yet.

Expected behavior:

```text
listTopics returns empty
listSessions returns empty
```

### Step 3: Save Topic Creates File

Write:

```text
saveTopic creates JSON file
```

Minimum implementation:

```text
repository saves a top-level data object
```

You do not need perfect final JSON yet.

### Step 4: Reload Topic

Write:

```text
saved topic can be loaded by a fresh repository
```

This proves persistence across object instances.

That is the key difference from the in-memory repository.

### Step 5: Save And Reload Session

Write:

```text
saved session can be loaded by a fresh repository
```

This forces you to handle:

```text
session ID
topic relationship
minutes
notes
tags
status
```

### Step 6: Corrupt JSON

Write:

```text
corrupt JSON throws StorageException
```

Create a file with invalid JSON text:

```text
not-json
```

Then construct/load the repository and assert a clear failure.

### Step 7: Wire App To JSON Repository

Once repository tests pass, update `App` wiring:

```text
JsonStudyLogRepository instead of InMemoryStudyLogRepository
```

Choose a simple default file path for the course. Later you can make it configurable.

## CLI Impact

After Day 5, separate CLI invocations should share state:

```text
make studylog topic add java
make studylog session add java 45 "records and constructors" java,basics
make studylog session list
```

Before Day 5, the final command starts with empty memory.

After Day 5, the final command should load JSON data created by earlier commands.

That is the user-visible payoff.

## Common Design Questions

### Should JSON Storage Extend InMemory Storage?

Probably not.

Prefer composition or duplication of simple collection behavior over inheritance.

`InMemoryStudyLogRepository` and `JsonStudyLogRepository` are sibling implementations:

```text
InMemoryStudyLogRepository implements StudyLogRepository
JsonStudyLogRepository implements StudyLogRepository
```

They share a contract, not a parent class.

If duplication becomes meaningful, extract a helper later. Do not start with an abstract base repository.

### Should The Repository Save On Every Change?

For this app, yes, at least for now.

It makes CLI behavior intuitive:

```text
command succeeds -> data is on disk
```

Batching writes is a performance optimization. You do not need it today.

### Should The CLI Know The File Path?

Eventually maybe, but keep it simple.

Good first shape:

```text
App chooses the Path
JsonStudyLogRepository receives the Path
StudyLogCommandRunner does not know the Path
```

The CLI boundary should parse user commands. Storage wiring belongs in `App` until Guice arrives.

### Should Tests Use The Real App Data File?

No.

Use `@TempDir`. Tests must not read or write your real study log.

### Should We Pretty-Print JSON?

Nice, but not essential.

Pretty JSON helps during learning because you can inspect the file. If enabling it is simple, do it. But behavior tests matter more than formatting.

## What Not To Build Today

Do not build:

```text
Guice modules
SQLite
schema migrations
cloud sync
locking/concurrency
multi-user storage
config files
automatic backups
interactive file recovery
custom JSON parser
```

Day 5 is already teaching enough:

```text
file I/O
Jackson
DTOs
storage exceptions
temporary-directory tests
repository substitution
domain reconstruction
```

Keep the scope tight.

## Day 5 Definition Of Done

You are done when:

```text
JsonStudyLogRepository implements StudyLogRepository.
The repository starts empty when the JSON file is missing.
Saving topics and sessions writes to disk.
A fresh repository can reload saved topics and sessions.
Corrupt JSON fails clearly.
Invalid saved data does not silently create invalid domain objects.
Tests use temporary directories.
Domain classes do not import Jackson or file APIs.
App can be wired to JSON storage for CLI persistence.
```

You should be able to explain:

```text
why persistence is a boundary
why missing files and corrupt files are different
why DTOs may be better than Jackson annotations on domain classes
why the service still depends on StudyLogRepository
why @TempDir keeps tests safe
where IOException should be translated
```

## Self-Check Questions

Before moving to Day 6, answer these:

```text
Which package owns JSON serialization?
Which package owns domain validation?
What happens when the data file is missing?
What happens when the data file is corrupt?
Can the CLI persist data across separate commands now?
If JSON were replaced by SQLite, which classes should change?
```

If the answer to the last question is "domain" or "service," revisit the repository boundary.

## Reflection

Write a short note:

```text
Did persistence pressure you to change the domain?
Was that pressure domain-driven or tool-driven?
Which DTO fields define the saved file shape?
Which test best proved persistence across runs?
What storage failure did you make explicit?
```

Day 5 turns your CLI from a process-local demo into a small durable application. Keep storage code honest, domain code clean, and tests isolated from real files.
