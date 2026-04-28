# Java Library Methods Guide

This guide is a practical map of common Java standard library APIs you will use while building StudyLog. It is not exhaustive. It is meant to help you recognize when the Java standard library already has a clear, idiomatic method for the job.

## Where To Look Things Up

The closest equivalent to MDN for Java is the official Java API documentation:

- Java 21 API docs: https://docs.oracle.com/en/java/javase/21/docs/api/
- Java 21 documentation home: https://docs.oracle.com/en/java/javase/21/
- Dev.java tutorials: https://dev.java/

How to use the API docs:

1. Search for the class, such as `String`, `List`, `Map`, or `Files`.
2. Open the class page.
3. Scan the method summary.
4. Check whether methods are instance methods or static methods.
5. Read parameter and return types carefully.

In VS Code, hover, autocomplete, and "Go to Definition" are also part of the learning workflow. The IDE can often show Javadocs inline.

## Rule Of Thumb

Prefer standard library methods when they express your intent directly.

Good:

```text
String.join("\n", lines)
```

Less clear:

```text
manually concatenate strings in a loop
```

But do not force library methods when a normal loop is clearer. Java developers still write loops.

## `String`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html

Common methods:

```text
isBlank()
isEmpty()
trim()
strip()
toLowerCase()
toUpperCase()
contains(...)
startsWith(...)
endsWith(...)
equals(...)
equalsIgnoreCase(...)
split(...)
replace(...)
formatted(...)
join(...)
valueOf(...)
```

Useful examples by intent:

```text
Check blank user input        text.isBlank()
Normalize a tag               text.toLowerCase()
Check a command prefix         command.startsWith("session")
Build simple formatted text    "Hello %s".formatted(name)
Join usage lines               String.join("\n", lines)
```

Notes:

- Use `isBlank()` for user input where whitespace-only text should count as blank.
- Use `equals(...)` for string comparison, not `==`.
- `strip()` is Unicode-aware whitespace trimming. `trim()` is older.

## Text Blocks

Docs: https://docs.oracle.com/en/java/javase/21/language/text-blocks.html

Text blocks are useful for multi-line string literals:

```java
String usage = """
        StudyLog

        Usage:
          studylog topic add <name>
        """;
```

Use text blocks when the text is fixed and naturally multi-line. Use `String.join` when the text is assembled from a collection.

## `Objects`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Objects.html

Common methods:

```text
requireNonNull(...)
equals(...)
hash(...)
toString(...)
```

Useful examples by intent:

```text
Reject null constructor input     Objects.requireNonNull(value)
Null-safe equality check          Objects.equals(a, b)
Build hashCode manually           Objects.hash(a, b, c)
```

For this course, `Objects.requireNonNull(...)` is the most important one. It clearly says `null` is not allowed here.

## `List`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html

Common methods:

```text
of(...)
copyOf(...)
get(index)
size()
isEmpty()
contains(...)
indexOf(...)
stream()
forEach(...)
```

Useful examples by intent:

```text
Create small fixed list       List.of("a", "b", "c")
Return safe copy              List.copyOf(items)
Check empty collection        items.isEmpty()
Read by index                 items.get(0)
```

Notes:

- `List` is an interface.
- `ArrayList` is one implementation.
- Prefer `List` in method signatures.
- Use `ArrayList` when you specifically need a mutable, growable list internally.

## `ArrayList`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayList.html

Common methods:

```text
add(...)
addAll(...)
remove(...)
clear()
get(index)
size()
isEmpty()
```

Use `ArrayList` when you need to build or mutate a list.

Typical shape:

```text
private final List<StudySession> sessions = new ArrayList<>();
```

The field can be typed as `List` while the implementation is `ArrayList`.

## `Set`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Set.html

Common methods:

```text
of(...)
copyOf(...)
add(...)
contains(...)
remove(...)
size()
isEmpty()
```

Use a `Set` when duplicates should not matter.

StudyLog example:

```text
tags on a session
```

If tag order matters, think more carefully. A normal `Set` communicates uniqueness, not ordering.

## `Map`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Map.html

Common methods:

```text
of(...)
copyOf(...)
put(...)
get(...)
getOrDefault(...)
containsKey(...)
remove(...)
keySet()
values()
entrySet()
computeIfAbsent(...)
```

Useful examples by intent:

```text
Look up topic by name          topicsByName.get(name)
Check duplicate topic          topicsByName.containsKey(name)
Group sessions by topic        map.computeIfAbsent(key, ...)
Iterate key/value pairs         map.entrySet()
```

Use a `Map` when lookup by key is central to the behavior.

StudyLog example:

```text
topic name -> Topic
topic id -> sessions
```

## `Collections`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Collections.html

Common methods:

```text
emptyList()
emptySet()
emptyMap()
sort(...)
unmodifiableList(...)
unmodifiableSet(...)
```

Modern Java often uses `List.of`, `Set.of`, `Map.of`, `List.copyOf`, and similar methods instead of older `Collections` helpers.

Still, `Collections` is common in existing Java code, so recognize it.

## `Optional`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html

Common methods:

```text
empty()
of(...)
ofNullable(...)
isPresent()
isEmpty()
orElse(...)
orElseThrow(...)
map(...)
filter(...)
```

Use `Optional` mainly as a return type when absence is expected.

Good:

```text
Optional<Topic> findTopic(String name)
```

Avoid by default:

```text
Optional<Topic> parameter
Optional<Topic> field
```

For this course, keep `Optional` simple. It is a signal that "not found" is a normal possibility.

## `Integer`, `Long`, and Primitive Parsing

Docs:

- `Integer`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Integer.html
- `Long`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Long.html

Common methods:

```text
Integer.parseInt(...)
Integer.valueOf(...)
Long.parseLong(...)
```

StudyLog example:

```text
parse session duration from command-line text
```

Parsing can throw if the input is invalid. In a CLI, catch that at the command boundary and turn it into a friendly user error.

## `Path` and `Files`

Docs:

- `Path`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Path.html
- `Files`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html

Common methods:

```text
Path.of(...)
Files.exists(...)
Files.readString(...)
Files.writeString(...)
Files.createDirectories(...)
Files.deleteIfExists(...)
```

Use these for modern file handling.

StudyLog example:

```text
read and write JSON persistence file
```

Tests that touch files should use temporary directories.

## `java.time`

Package docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/package-summary.html

Important classes:

```text
Instant
LocalDate
ZoneId
Duration
Clock
```

Useful examples by intent:

```text
Point in time                 Instant
Calendar date                 LocalDate
User/system time zone          ZoneId
Elapsed amount of time         Duration
Testable current time          Clock
```

For StudyLog, use `Clock` anywhere current time is needed. Do not hide `Instant.now()` deep in business logic.

## Streams

Package docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html

Common methods:

```text
stream()
filter(...)
map(...)
sorted(...)
toList()
count()
anyMatch(...)
allMatch(...)
findFirst()
collect(...)
```

Streams are useful for collection transformations.

Good fits:

```text
filter sessions by topic
map sessions to durations
sort summaries by minutes
```

Use normal loops when the logic is easier to read as steps.

## `Collectors`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Collectors.html

Common methods:

```text
groupingBy(...)
counting()
summingInt(...)
toList()
toSet()
joining(...)
```

Useful examples by intent:

```text
Group sessions by topic        Collectors.groupingBy(...)
Sum minutes                    Collectors.summingInt(...)
Join text                      Collectors.joining("\n")
```

Collectors become useful around reporting and summaries. Do not rush them on Day 1.

## `Comparator`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html

Common methods:

```text
comparing(...)
comparingInt(...)
reversed()
thenComparing(...)
naturalOrder()
```

StudyLog example:

```text
sort topic summaries by total minutes descending
```

Sorting logic should be explicit when output order matters.

## `UUID`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/UUID.html

Common methods:

```text
randomUUID()
fromString(...)
toString()
```

Useful for simple IDs in learning projects.

For more testable domain objects, consider whether IDs should be passed in rather than generated inside constructors.

## `System` and `PrintStream`

Docs:

- `System`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html
- `PrintStream`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/PrintStream.html

Common members/methods:

```text
System.out
System.err
System.exit(...)
println(...)
print(...)
printf(...)
```

Use `System.out` for normal user-facing CLI output.

Use `System.err` for error output.

Avoid `System.exit(...)` in code you want to test easily. Prefer returning an exit code from testable code, then let the outermost entry point decide what to do.

## `Math`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html

Common methods:

```text
max(...)
min(...)
abs(...)
round(...)
floor(...)
ceil(...)
```

Useful for numeric calculations. For StudyLog, duration validation is likely simple enough that you may not need much `Math`.

## `Pattern`

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html

Use regular expressions sparingly.

Good fit:

```text
validate a very specific text shape
```

Poor fit:

```text
parse an entire command language
```

For command parsing, prefer explicit string handling first. Add a CLI library later if the parsing grows.

## Arrays

Docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html

Common methods:

```text
Arrays.asList(...)
Arrays.copyOf(...)
Arrays.equals(...)
Arrays.sort(...)
Arrays.toString(...)
```

Arrays still matter in Java.

Common places:

```text
String[] args in main
varargs
low-level APIs
primitive performance-sensitive code
```

For normal application collections, prefer `List`, `Set`, or `Map`.

## Choosing Arrays, `List`, `Set`, and `Map`

Use this as a starting point:

```text
Need ordered collection of items       List
Need uniqueness                        Set
Need lookup by key                     Map
Need JVM entry args or low-level data  array
```

Prefer method signatures like:

```text
List<String>
Set<Tag>
Map<String, Topic>
```

over arrays for application-level collections.

Arrays are fixed-size and mutable. Lists are usually easier to work with in domain and service code.

## StudyLog Cheat Sheet

Day 1:

```text
String.join
List.of
System.out.println
IllegalArgumentException
```

Day 2:

```text
String.isBlank
String.toLowerCase
Objects.requireNonNull
UUID
List.copyOf
Set.copyOf
```

Day 3:

```text
Map.get
Map.containsKey
Map.put
List.copyOf
Set.copyOf
stream/filter/toList
```

Day 4:

```text
Integer.parseInt
System.err
switch expressions
```

Day 5:

```text
Path.of
Files.exists
Files.readString
Files.writeString
```

Day 9:

```text
Instant
LocalDate
ZoneId
Duration
Clock
Comparator.comparingInt
Collectors.groupingBy
```

## Final Rule

If the standard library method name says exactly what you mean, use it.

If using the library method makes the code harder to read, use the simple loop.

Idiomatic Java is not "no loops." Idiomatic Java is clear intent.
