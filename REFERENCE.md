# Java Reference Notes

This file is the ongoing knowledge source for Java concepts that come up while building StudyLog. It is intentionally practical: concepts should connect back to code you are writing in this project.

## Method Declarations

A Java method declaration usually has this shape:

```java
[access modifier] [other modifiers] returnType methodName(parameters) {
    // method body
}
```

Example:

```java
public static void main(String[] args) {
    System.out.println(usageText());
}
```

Breakdown:

```text
public          access modifier
static          class-level modifier
void            return type
main            method name
String[] args   parameter list
```

Not every method needs every part. For example, a package-private instance method returning a string could look like:

```java
String usageText() {
    return "StudyLog";
}
```

There is no explicit access modifier there, so Java treats the method as package-private.

## Access Modifiers

Access modifiers control where code can be used from.

```text
public       accessible from anywhere
protected    accessible from the same package and from subclasses
no keyword   package-private; accessible only from the same package
private      accessible only inside the same class
```

Package-private is common in idiomatic Java. Not every class or method should be public. A smaller public API is easier to maintain because fewer callers can depend on internal details.

For this project:

- Use `public` for entry points and APIs that genuinely need to be used from other packages.
- Use package-private by default for helper classes and methods inside one package.
- Use `private` for implementation details inside a class.
- Avoid `protected` until inheritance is actually part of the design.

## `public`

`public` means code from any package can access the class, method, or field.

For the application entry point, Java expects:

```java
public static void main(String[] args)
```

The JVM launcher needs to be able to call `main`, so `main` must be public.

In normal application code, do not make something public just because the IDE generated it that way. Public is a design commitment.

## Package-Private

If you omit an access modifier, the member is package-private:

```java
class UsageFormatter {
    String format() {
        return "StudyLog";
    }
}
```

This means only code in the same package can use it.

Package-private is useful when a class is part of an internal implementation but does not need to be exposed to the rest of the application.

## `private`

`private` means only the current class can access the member.

Use `private` for helper methods and fields that are implementation details.

Example shape:

```java
private static String usageText() {
    return "StudyLog";
}
```

If tests need to call a private method directly, that is usually a design smell. Prefer testing behavior through a public or package-private method that represents real application behavior.

## `static`

`static` means the member belongs to the class itself, not to an instance of the class.

A static method is called from the class:

```java
App.main(args);
```

An instance method is called from an object:

```java
App app = new App();
app.run(args);
```

The JVM calls `main` before your application has created any objects, so `main` must be static.

Good uses of `static`:

- `main`, because it is the JVM entry point.
- Constants.
- Small pure helper methods.
- Factory methods.

Be careful with `static` for business logic. Static methods cannot receive dependencies through constructors, so they can make testing and refactoring harder when overused.

For StudyLog, an idiomatic early shape is:

```text
static main method
  delegates to normal testable code
```

## Instance Methods

Instance methods belong to objects. They are the default choice for behavior that depends on object state or collaborators.

Conceptual example:

```java
class StudyLogApp {
    int run(String[] args) {
        // parse commands and return an exit code
    }
}
```

Later in the course, this shape becomes useful because `StudyLogApp` can receive dependencies through its constructor, such as a service or repository.

## `void`

`void` is the return type that means "this method returns nothing."

Example:

```java
void printUsage() {
    System.out.println("StudyLog");
}
```

Use `void` when the purpose of a method is a side effect, such as:

- Printing output.
- Saving a file.
- Mutating state.
- Sending a message.

For testability, prefer returning values when the core behavior is really calculation or formatting.

More testable:

```text
usageText returns a string
main prints that string
```

Less testable:

```text
usageText directly prints to System.out
```

Printing can still be tested, but returning a value is simpler for Day 1.

## Return Types

Every Java method declares exactly what it returns.

Examples:

```java
String usageText()
int exitCode()
boolean isValid()
Topic createTopic()
List<StudySession> listSessions()
Optional<Topic> findTopic()
void printUsage()
```

Primitive return types include:

```text
int
long
double
boolean
char
byte
short
float
```

Reference return types include classes, records, enums, interfaces, arrays, and generic types:

```text
String
Topic
SessionStatus
String[]
List<String>
Map<String, Topic>
Optional<Topic>
```

Unlike JavaScript, Java method callers can see the return type at compile time. That makes method signatures part of the design.

## `main`

`main` is special because it is the conventional JVM entry point.

The standard shape is:

```java
public static void main(String[] args)
```

Meaning:

```text
public   the JVM launcher can call it
static   the JVM does not need to create an object first
void     it does not return a value to Java code
main     the expected entry-point method name
args     command-line arguments
```

For example, if a user runs:

```text
studylog topic add java
```

then the arguments are conceptually:

```text
args[0] = "topic"
args[1] = "add"
args[2] = "java"
```

Day 1 does not require full argument parsing yet. It is enough for `main` to print top-level usage text.

## Testing Code Around `main`

Testing `main` directly is usually awkward because `main` touches process-level concerns:

- command-line arguments
- stdout
- stderr
- exit codes
- process startup

The idiomatic move is to keep `main` thin and put behavior in normal methods or classes.

Good Day 1 shape:

```text
main(args)
  prints usageText()

usageText()
  returns the help text
```

Then a test can inspect the returned string instead of capturing console output.

Later shape:

```text
main(args)
  creates application dependencies
  calls app.run(args)
  exits with the returned code
```

That lets most behavior be tested without launching a real process.

## Lambdas

A Java lambda is an anonymous function-like expression. It is commonly used when an API wants a small block of behavior.

Expression body:

```java
() -> App.buildUsageText(null)
```

Block body:

```java
() -> {
    App.buildUsageText(null);
}
```

This is similar to JavaScript arrow functions:

```javascript
() => expression
() => {
  // statements
}
```

The Java arrow is `->`, not `=>`.

Use an expression body when the lambda is a single expression. Use a block body when you need multiple statements.

Example with JUnit's `assertThrows`:

```java
IllegalArgumentException exception = assertThrows(
    IllegalArgumentException.class,
    () -> {
        App.buildUsageText(null);
    }
);
```

The lambda is passed to JUnit. JUnit runs it and verifies that it throws the expected exception type.

If a block-bodied lambda returns a value, Java requires an explicit `return`:

```java
() -> {
    String text = App.buildUsageText(new String[] {"session list"});
    return text.length();
}
```

For `assertThrows`, the lambda does not need to return a value. It only needs to run the code that should throw.

Important syntax notes:

- Lambda parameters go on the left side of `->`.
- The body goes on the right side.
- Statements inside a block body need semicolons.
- A block body with a return value needs `return`.
- A lambda can use variables from the surrounding method if they are final or effectively final.

Day 1 rule of thumb:

- Use lambdas in tests when JUnit asks for executable behavior.
- Keep the lambda small.
- If the lambda needs many setup steps, move setup before the assertion.

## Day 1 Rule of Thumb

Keep this mental model:

```text
main is an adapter for the JVM
normal methods/classes contain behavior
tests should target behavior
```

So for Day 1:

- It is fine for `main` to be `public static void`.
- It is good for usage text to come from a separate method.
- It is better to test the usage text method than to test `main` directly.
- It is too early to build a full command framework.
