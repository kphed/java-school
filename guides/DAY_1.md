# Day 1 Guide: Java Project Setup and Mental Model

This guide explains the Day 1 concepts without requiring a deep documentation detour. The goal is to make the basic Java workflow feel understandable: edit, compile, test, run.

By the end of Day 1, you should be able to look at this path and explain why every part exists:

```text
src/main/java/com/example/studylog/App.java
```

You should also be able to run:

```text
mvn test
mvn package
mvn exec:java
```

and understand what Maven and Java are doing.

## The Big Picture

In Java, you usually work with three layers of tooling:

```text
JDK     provides Java itself
Maven   builds, tests, packages, and manages dependencies
IDE     helps you edit, navigate, run, and debug
```

For this course, Maven is the source of truth. VS Code is your editor. If VS Code and Maven disagree, trust the terminal command first and then fix the IDE setup.

The Day 1 feedback loop is:

```text
edit Java file
run mvn test
fix compiler/test failures
run mvn exec:java
inspect app output
run mvn package
```

This loop matters more than writing a lot of code.

## What The JDK Provides

The JDK is the Java Development Kit. It is the toolkit needed to write, compile, and run Java programs.

It provides:

- The Java compiler.
- The Java runtime.
- The standard library.
- Core command-line tools.
- Documentation for built-in Java APIs.

Important commands:

```text
java
javac
jar
```

`java` runs compiled Java programs.

`javac` compiles `.java` source files into `.class` bytecode files.

`jar` packages compiled classes and resources into a `.jar` file.

In normal Maven projects, you rarely call `javac` or `jar` directly. Maven calls them for you. But it is important to know they exist.

The JDK also includes the Java standard library. That is where classes like these come from:

```text
String
System
IllegalArgumentException
List
Map
Path
Instant
```

When your app uses `System.out.println(...)`, that is not Maven. That is Java's standard library.

## JDK Versus JRE

You may see older references to the JRE.

Conceptually:

```text
JRE   runtime for running Java
JDK   runtime plus developer tools
```

As a developer, install and use the JDK. Do not worry much about the JRE for this course.

## What Maven Provides

Maven is the build tool. It gives Java projects a standard structure and a standard set of commands.

Maven provides:

- Project metadata through `pom.xml`.
- Dependency management.
- A standard directory layout.
- A build lifecycle.
- Test execution.
- Packaging.
- Plugins for extra tasks.

The closest JavaScript comparison is:

```text
package.json       pom.xml
npm install        Maven dependency resolution
npm test           mvn test
npm run build      mvn package
npm scripts        Maven plugins/goals
node_modules       ~/.m2/repository
```

The comparison is useful, but Maven is more convention-driven than npm. Maven expects a specific project shape and gives you standard lifecycle commands.

## The `pom.xml`

`pom.xml` is the Maven project file. POM means Project Object Model.

It tells Maven things like:

- What the project is called.
- What Java version to compile for.
- What dependencies the project uses.
- What plugins participate in the build.
- How tests should run.
- How packaging should work.

Important coordinates in `pom.xml`:

```text
groupId     organization or namespace
artifactId  project/package name
version     project version
```

For this project:

```text
groupId     com.example.studylog
artifactId  studylog
version     1.0-SNAPSHOT
```

Together, these identify the artifact Maven builds.

## Dependencies Versus Plugins

This distinction is important.

Dependencies are libraries your code uses.

Examples:

```text
JUnit
AssertJ
Jackson
Guice
```

Plugins are tools Maven uses while building.

Examples:

```text
maven-compiler-plugin
maven-surefire-plugin
exec-maven-plugin
maven-jar-plugin
```

If your Java source imports a library, that library is usually a dependency.

If Maven uses something to compile, test, run, or package the project, that thing is usually a plugin.

The Maven Exec Plugin is a plugin because it teaches Maven how to run your application with:

```text
mvn exec:java
```

## Why Java Source Files Live Under `src/main/java`

Maven uses a standard directory layout.

The most important directories are:

```text
src/main/java       production Java source code
src/main/resources  production non-Java resources
src/test/java       test Java source code
src/test/resources  test non-Java resources
target              generated build output
```

Your app code belongs in:

```text
src/main/java
```

Your test code belongs in:

```text
src/test/java
```

Maven knows these paths by convention. You do not need to manually tell Maven where normal source and test files live.

This is different from many JavaScript projects, where structure varies more by framework or team preference. In Java/Maven projects, the standard layout helps tools work consistently.

## What Goes In `target/`

`target/` is generated output.

Maven writes compiled classes, test reports, and packaged artifacts there.

Examples:

```text
target/classes
target/test-classes
target/surefire-reports
target/studylog-1.0-SNAPSHOT.jar
```

You generally do not edit anything in `target/`.

If something seems strange, you can usually delete `target/` and rebuild. Maven can regenerate it.

## How Package Names Map To Directories

At the top of your `App.java`, you have a package declaration:

```java
package com.example.studylog;
```

That package maps to this directory path under `src/main/java`:

```text
com/example/studylog
```

So the full file path is:

```text
src/main/java/com/example/studylog/App.java
```

The class's full name is:

```text
com.example.studylog.App
```

This is called the fully qualified class name.

Java package names are usually lowercase and often start with a reversed domain name:

```text
com.google.common
org.junit.jupiter
dev.khoaphan.studylog
```

The purpose is namespace uniqueness. Many libraries may have a class named `App`, `User`, `Config`, or `Repository`. Packages prevent those names from colliding.

## Package Names Versus JavaScript Imports

In JavaScript, file location and import path often drive the module system:

```javascript
import { thing } from "./thing";
```

In Java, the package declaration is part of the class identity:

```java
package com.example.studylog;
```

Then another class can import it by its package-qualified name:

```java
import com.example.studylog.App;
```

For this course, keep the package path and directory path aligned. If they disagree, Java tooling will become confusing quickly.

## What `public static void main(String[] args)` Is Doing

This is the standard Java application entry point:

```java
public static void main(String[] args)
```

Breakdown:

```text
public        the JVM launcher can call it
static        the JVM can call it without creating an App object first
void          it returns no value
main          the conventional entry-point method name
String[] args command-line arguments passed to the program
```

The JVM needs a predictable method to call when a program starts. That method is `main`.

In your app, the flow is currently conceptually:

```text
Maven starts Java
Java finds com.example.studylog.App
Java calls App.main(args)
main prints usage text
```

## Why `main` Is Usually Kept Small

`main` is a startup adapter. It connects the outside world to your application.

It naturally touches process-level concerns:

- command-line arguments
- stdout
- stderr
- exit codes
- application wiring

That makes it awkward to test directly.

The Day 1 design habit is:

```text
main should call testable code
testable code should contain behavior
```

So instead of putting all behavior in `main`, you might have a normal method that builds usage text, and `main` only prints it.

This is also the first SOLID lesson:

```text
Single Responsibility Principle:
main starts/adapts the app; it should not own every app behavior.
```

## How Command-Line Arguments Reach Java

When a user runs a command, the shell splits the command into tokens and passes those tokens to the program.

Example command:

```text
studylog topic add java
```

The program name is used to start the program. The remaining tokens become `args`.

Conceptually:

```text
args[0] = "topic"
args[1] = "add"
args[2] = "java"
```

For quoted text:

```text
studylog session add java 45 "records and constructors"
```

the quoted part is one argument:

```text
args[0] = "session"
args[1] = "add"
args[2] = "java"
args[3] = "45"
args[4] = "records and constructors"
```

Day 1 does not require real command parsing. You only need to know that `String[] args` is where command-line input arrives.

Command parsing becomes important on Day 4.

## Printing Usage Text

Usage text means help text.

For Day 1, top-level usage text is enough:

```text
StudyLog

Usage:
  studylog topic add <name>
  studylog session add <topic> <minutes> <notes>
  studylog session list
  studylog summary weekly
```

You do not need to implement:

```text
studylog topic add --help
```

yet. Nested command help can wait until command routing exists.

In Java, the basic output API is:

```java
System.out.println(...)
```

`System.out` is a `PrintStream`. `println` prints text and then a newline.

For Day 1, printing to stdout is fine. Later, for testability, command code may accept a writer or stream instead of directly using `System.out`.

## How To Run The App From Maven

With the Maven Exec Plugin configured, you can run:

```text
mvn exec:java
```

That asks Maven to run the `exec` plugin's `java` goal.

The plugin needs to know your main class:

```text
com.example.studylog.App
```

That is why the fully qualified class name matters.

When you run `mvn exec:java`, Maven may compile first if needed, then starts your Java program.

## How To Run Tests From Maven

Run:

```text
mvn test
```

This tells Maven to run the build lifecycle up to the `test` phase.

Conceptually, Maven will:

```text
validate project
compile main source
compile test source
run tests
write test reports
```

JUnit is the testing framework. Maven Surefire is the Maven plugin that runs tests during `mvn test`.

So the relationship is:

```text
JUnit       defines and executes test behavior
Surefire    integrates test execution into Maven
Maven       runs the lifecycle phase
```

Test files live under:

```text
src/test/java
```

A test for:

```text
src/main/java/com/example/studylog/App.java
```

normally lives at:

```text
src/test/java/com/example/studylog/AppTest.java
```

The package usually matches:

```java
package com.example.studylog;
```

That lets the test access package-private code in the same package.

## Reading Maven Test Output

When `mvn test` passes, look for a summary like:

```text
BUILD SUCCESS
```

When it fails, Maven usually tells you:

- whether compilation failed
- whether test compilation failed
- which test failed
- the expected value
- the actual value
- where reports were written

Test reports are often under:

```text
target/surefire-reports
```

Do not start by reading every report file. First read the terminal failure. Use the reports when the terminal output is not enough.

## How To Package The App

Run:

```text
mvn package
```

This tells Maven to run the lifecycle through the `package` phase.

Conceptually:

```text
compile
test
package
```

For a basic Java project, packaging usually creates a JAR:

```text
target/studylog-1.0-SNAPSHOT.jar
```

A JAR is a Java archive. It is a zip-like file containing compiled classes and metadata.

Important Day 1 note: a JAR existing does not always mean it is directly executable with `java -jar`. Executable JARs require additional manifest/dependency configuration. That is a later packaging concern.

For now, `mvn package` proves Maven can compile, test, and produce an artifact.

## Common Day 1 Errors

### Package And Folder Do Not Match

If the file path says:

```text
src/main/java/com/example/studylog/App.java
```

then the file should usually begin with:

```java
package com.example.studylog;
```

If these disagree, imports and tooling may become confusing.

### Maven Uses The Wrong Java Version

Check:

```text
java -version
mvn -version
```

For this course, prefer Java 21 for both.

If Maven reports Java 25 while `java` reports Java 21, set `JAVA_HOME` to Java 21.

### Plugin Is In The Wrong Place

Dependencies go under:

```text
<dependencies>
```

Build plugins go under:

```text
<build>
  <plugins>
```

or sometimes:

```text
<build>
  <pluginManagement>
    <plugins>
```

For a simple single project, putting runnable plugins directly under `<build><plugins>` is often clearer. `pluginManagement` mainly defines plugin versions/configuration for use by child projects or later plugin declarations.

If `mvn exec:java` cannot find the plugin configuration, inspect where the plugin is declared.

### Tests Cannot Find JUnit

Check that JUnit dependencies are under:

```text
<dependencies>
```

and have:

```text
<scope>test</scope>
```

Test scope means the dependency is available for tests but not needed by production code.

## Day 1 Best Practices

- Keep `main` tiny.
- Keep package names lowercase.
- Keep class names in `UpperCamelCase`.
- Keep methods and variables in `lowerCamelCase`.
- Name constants in `UPPER_SNAKE_CASE` without a leading underscore.
- Use `mvn test` as the source of truth.
- Put production code under `src/main/java`.
- Put test code under `src/test/java`.
- Do not edit files under `target/`.
- Avoid extra libraries until you know what problem they solve.
- Test ordinary methods instead of testing `main` directly.

## Idiomatic Java Takeaways From The Day 1 App

The first version of StudyLog is intentionally small, but it already exercises several habits that matter in larger Java systems.

### Keep Public API Small

If a field, method, or class does not need to be used from outside its class or package, do not make it public.

Prefer:

```text
private static final
```

for constants that are implementation details of one class.

Public API is a design commitment. Other code can start depending on it, and changing it later becomes harder.

### Prefer Immutable Collections For Constants

For fixed command usage lines, prefer an immutable collection over an array.

Reason:

```text
final String[] values
```

means the variable cannot point at a different array, but the array contents can still be changed.

By contrast:

```text
List.of(...)
```

creates an unmodifiable list. That better communicates "these values are fixed."

### Use Java Naming Conventions

Java naming conventions are part of readability.

Use:

```text
App                  class
buildUsageText       method
texts                local variable
COMMAND_USAGE_TEXTS  constant
```

Avoid leading underscores for ordinary fields and constants. In Java, a leading underscore is not the normal convention for private members.

### Prefer Library Methods Over Manual Loops When They Express The Idea

For a broader list of common standard library methods, see [Library Methods Guide](LIBRARY_METHODS.md).

If the behavior is "join these lines with newline separators," this is clearer:

```text
String.join("\n", texts)
```

than manually accumulating a string in a loop.

Manual loops are still important. Use them when they make decisions clearer. But when the standard library names the exact operation, prefer the standard library.

### Be Precise About Trailing Newlines

These are different strings:

```text
"a\nb\nc"
"a\nb\nc\n"
```

`String.join("\n", texts)` places separators between items. It does not add a final trailing newline.

That is usually a good choice for a method that returns text. Then `System.out.println(...)` can add the terminal newline when printing.

### Tests Should Describe Behavior

Prefer behavior-focused test names:

```text
buildUsageTextRejectsNullTexts
buildUsageTextReturnsEmptyStringForNoTexts
buildUsageTextJoinsCommandsWithNewlines
```

Avoid vague names:

```text
testBuildUsageText
testApp
shouldWork
```

Good test names become lightweight documentation.

### Avoid Low-Value Negative Assertions

If one assertion already proves the exact expected output, extra `assertNotEquals` checks often add noise.

Prefer one strong positive assertion over several weak negative assertions.

### SOLID Lesson: Single Responsibility Principle

Day 1 is mostly about SRP.

Good split:

```text
main
  handles JVM startup and printing

buildUsageText
  builds usage text
```

This keeps process startup separate from formatting behavior. It also makes the formatting behavior easy to test.

Do not over-apply SOLID yet. A separate `UsageTextBuilder` class would be unnecessary for this tiny Day 1 app. The principle is clarity of responsibility, not maximum number of classes.

## What You Should Be Able To Explain

Before moving to Day 2, explain these out loud:

1. The JDK provides the compiler, runtime, tools, and standard library.
2. Maven provides build lifecycle, dependency management, tests, packaging, and plugins.
3. `src/main/java` is Maven's standard location for production Java source.
4. `src/test/java` is Maven's standard location for test Java source.
5. `com.example.studylog` maps to `com/example/studylog`.
6. `com.example.studylog.App` is the fully qualified class name.
7. `main` is the JVM entry point.
8. `String[] args` receives command-line arguments.
9. `mvn test` compiles and runs tests.
10. `mvn package` runs tests and creates a packaged artifact.

## Minimal Day 1 Completion Checklist

You are done with Day 1 when:

- `mvn -version` uses Java 21.
- `mvn test` passes.
- `mvn exec:java` prints StudyLog usage text.
- `mvn package` creates a JAR under `target/`.
- You can explain why `App.java` lives under `src/main/java/com/example/studylog`.
- You can explain why `AppTest.java` lives under `src/test/java/com/example/studylog`.
- You can explain why `main` should stay small.

## References

- Maven Getting Started Guide: https://maven.apache.org/guides/getting-started/index.html
- Maven Standard Directory Layout: https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html
- Maven Build Lifecycle: https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
- Maven Surefire Plugin: https://maven.apache.org/surefire/maven-surefire-plugin/
- Maven Exec Plugin: https://www.mojohaus.org/exec-maven-plugin/
- Java 21 Documentation: https://docs.oracle.com/en/java/javase/21/
- Java Command-Line Arguments Tutorial: https://docs.oracle.com/javase/tutorial/essential/environment/cmdLineArgs.html
- JUnit 5 User Guide: https://docs.junit.org/current/user-guide/
