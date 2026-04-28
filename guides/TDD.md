# TDD Guide

This guide explains how to practice test-driven development while building StudyLog. The goal is not to become dogmatic. The goal is to use tests to clarify behavior, improve design, and make refactoring safer.

TDD works best when you keep the cycle small.

```text
Red    write a failing test for one behavior
Green  write the simplest code that passes
Refactor improve the code while tests stay green
```

## What TDD Is

TDD means writing a test before writing the implementation for a behavior.

The test should describe what the code should do from the caller's point of view.

Good TDD question:

```text
What behavior should exist next?
```

Less useful question:

```text
What class do I feel like creating next?
```

The test is the first caller of your API. That pressure is valuable. If a behavior is hard to test, the design may be too coupled, too stateful, or hiding dependencies.

## What TDD Is Not

TDD does not mean:

- Writing every test before any exploration.
- Testing private methods directly.
- Mocking everything.
- Creating interfaces for every class.
- Freezing the design too early.
- Refusing to write code until the perfect test exists.

TDD is a feedback loop, not a ceremony.

## When To Use TDD

Use TDD when:

- The behavior is clear enough to describe.
- You are adding a domain rule.
- You are fixing a bug.
- You are adding a service method.
- You are refactoring risky code.
- You want to force a cleaner API.

Use a short spike first when:

- You are exploring an unfamiliar Java API.
- You do not yet know what the design should look like.
- You are learning a library's basic mechanics.

After a spike, either delete the spike or immediately add tests before building on it.

## The TDD Loop

### 1. Choose One Behavior

Pick the smallest useful behavior.

Good:

```text
blank topic names are rejected
tags are normalized to lowercase
sessions cannot have non-positive duration
weekly summary excludes sessions outside the selected week
```

Too broad:

```text
topic management works
session service works
weekly summaries work
```

If the behavior needs the word "and" several times, split it.

### 2. Write The Test Name First

The test name should read like a behavior sentence.

Examples:

```text
rejectsBlankTopicName
normalizesTagNameToLowercase
addingSessionForMissingTopicFails
weeklySummaryExcludesSessionsBeforeSelectedWeek
```

Avoid:

```text
testTopic
testAdd
shouldWork
```

A good test name often reveals the missing production behavior before you write any assertions.

### 3. Write The Assertion

Write the assertion before the setup if that helps you clarify the expected result.

Ask:

```text
What should the caller observe?
```

Prefer observable behavior:

- returned value
- thrown exception
- changed state visible through a public method
- written file contents at a storage boundary
- exit code and output at a CLI boundary

Avoid asserting private implementation details.

### 4. Make The Test Fail For The Right Reason

Run the test before implementing.

Use:

```text
mvn -Dtest=ClassName#methodName test
```

or run the whole suite:

```text
mvn test
```

The failure should be meaningful.

Good failure:

```text
expected IllegalArgumentException but nothing was thrown
```

Less useful failure:

```text
test does not compile because the test imports the wrong package
```

Compilation failure can be part of TDD when you are designing a new API, but make sure you understand whether the failure is from missing production code or from a mistake in the test.

### 5. Write The Simplest Passing Code

Do not solve future behaviors yet.

If the test says blank topic names fail, write enough code to reject blank topic names. Do not also add tag parsing, persistence, and CLI routing.

The discipline is:

```text
one behavior
one failing test
one small implementation
```

### 6. Refactor

After the test passes, improve the code.

Refactoring means changing structure without changing behavior.

Look for:

- unclear names
- duplicated validation
- public members that can be private
- long methods
- hidden dependencies
- unnecessary abstractions
- tests that are too coupled to implementation

Run tests after refactoring.

## Java-Specific TDD Habits

### Prefer Constructor Injection

If a class needs a collaborator, pass it through the constructor.

This makes tests straightforward because the test can provide a simple real object, fake, or mock.

Avoid hiding dependencies in:

- static globals
- direct file paths deep in business logic
- `Instant.now()` inside domain code
- direct construction of low-level dependencies inside services

### Keep `main` Thin

Do not TDD `main` directly unless you are doing end-to-end tests.

Instead:

```text
main
  delegates to testable app runner
```

Test the runner, service, domain, or formatter.

### Test Exceptions Clearly

For invalid input, use JUnit's `assertThrows`.

Test both:

- the exception type
- the message, if the message helps users or developers

If exact wording is likely to change often, assert only the type or a stable part of the message.

### Use Real Objects First

In Java, over-mocking is common and harmful.

Prefer real objects when they are:

- fast
- deterministic
- simple
- in-memory

Use mocks when:

- the collaborator is slow
- the collaborator performs I/O
- you need to verify an important interaction
- there is no simple state-based assertion

Do not mock value objects, records, strings, lists, or simple domain objects.

### Keep Tests Deterministic

Tests should not depend on:

- current wall-clock time
- files in your home directory
- test execution order
- random values without a fixed seed
- network availability

Use:

- `Clock.fixed(...)` for time
- `@TempDir` for files
- explicit test data
- in-memory repositories

## Test Shape

A readable test usually has three parts:

```text
Arrange  create the starting state
Act      perform one behavior
Assert   verify the result
```

You do not need comments for these sections in every test. If the test is small and clear, blank lines are enough.

Example shape:

```java
@Test
void behaviorName() {
    // arrange

    // act

    // assert
}
```

In real code, remove obvious comments when names and spacing are enough.

## Good TDD Granularity

Good TDD steps are small enough that failure is easy to understand.

For Day 2 domain modeling, good steps are:

```text
reject blank topic name
trim topic name if you choose that rule
preserve valid topic name
reject zero duration
reject negative duration
normalize tag case
```

Poor step:

```text
implement the entire domain model
```

The smaller step gives faster feedback and clearer design pressure.

## Testing Pyramid For StudyLog

Use this rough shape:

```text
Many domain tests
Some service tests
Some storage integration tests
Some CLI boundary tests
Very few full-process tests
```

Domain tests should be the fastest and most numerous.

Storage and CLI tests are valuable, but they are heavier. Use them to prove boundaries, not every tiny branch.

## TDD And SOLID

TDD can help SOLID design, but it does not guarantee it.

Useful signals:

- Hard-to-test class may have too many responsibilities.
- Test requiring many mocks may indicate too much coupling.
- Hidden file/time/random dependencies may violate dependency inversion.
- Large setup may mean the API is not caller-friendly.
- Brittle tests may be coupled to implementation rather than behavior.

Do not respond to every signal by adding an interface. First ask:

```text
What responsibility is unclear?
What dependency is hidden?
What behavior am I really testing?
```

## TDD Workflow For A New Domain Rule

Use this loop:

1. Write a test name that describes the rule.
2. Write the assertion.
3. Run the test and see it fail.
4. Add the smallest production code.
5. Run the focused test.
6. Run the relevant class's tests.
7. Refactor names or structure.
8. Run `mvn test`.

Example behavior, stated without code:

```text
Topic rejects blank names.
```

Expected test idea:

```text
Creating a topic with blank input throws IllegalArgumentException.
```

Production change:

```text
Add validation where Topic is constructed.
```

Refactor question:

```text
Is the exception message clear?
Is validation close to the invariant?
```

## TDD Workflow For A Bug Fix

Bug fixes are where TDD is most obviously useful.

Use this loop:

1. Reproduce the bug manually or with a failing test.
2. Write the smallest failing test that captures the bug.
3. Confirm the test fails.
4. Fix the bug.
5. Confirm the test passes.
6. Run the wider suite.

Do not fix first and then write a test that you only know passes. The failing test proves you captured the bug.

## TDD Workflow For Refactoring

For refactoring, the order is different:

1. Start with passing tests.
2. Add missing characterization tests if behavior is risky or unclear.
3. Make one structural change.
4. Run focused tests.
5. Run full tests.
6. Repeat.

Do not change behavior and refactor in the same step unless the behavior change is intentionally covered by a new test.

## Common TDD Mistakes

### Testing Implementation Instead Of Behavior

Bad signs:

- verifying private helper calls
- asserting exact internal data structure choices
- mocking every collaborator
- tests fail after harmless refactors

Better:

- assert returned values
- assert visible state
- assert boundary output
- assert meaningful exceptions

### Writing Tests That Are Too Large

If one test checks five behaviors, a failure is harder to understand.

Split by behavior.

### Adding Abstractions Too Early

TDD may make you want interfaces everywhere.

Resist that.

Add an interface when:

- it marks a real boundary
- there are multiple meaningful implementations
- tests or design benefit from substitutability

Do not add an interface just because a class is tested.

### Skipping The Refactor Step

Red-green without refactor creates working code with accumulating mess.

The refactor step is where design improves.

### Treating Coverage As The Goal

Coverage can identify untested areas, but high coverage does not guarantee useful tests.

The goal is confidence in behavior.

## Practical Commands

Run all tests:

```text
mvn test
```

Run one test class:

```text
mvn -Dtest=AppTest test
```

Run one test method:

```text
mvn -Dtest=AppTest#buildUsageTextJoinsCommandsWithNewlines test
```

Run tests after a clean rebuild:

```text
mvn clean test
```

Use focused tests while developing. Use the full suite before moving on.

## Daily TDD Practice For This Course

For each day, pick at least one behavior to write test-first.

Suggested practice:

- Day 1: usage text joins commands with newlines.
- Day 2: blank topic names are rejected.
- Day 3: adding a duplicate topic fails.
- Day 4: unknown command returns non-zero.
- Day 5: missing JSON file starts empty.
- Day 6: service still works without Guice in tests.
- Day 7: parameterized validation tests.
- Day 8: regression tests before refactoring risky behavior.
- Day 9: fixed clock makes weekly summary deterministic.
- Day 10: packaging smoke test or architecture checklist.

One test-first behavior per day is enough to build the muscle.

## TDD Checklist

Before implementation:

- Can I state the behavior in one sentence?
- Do I know what the caller should observe?
- Is this test at the right level?

While writing the test:

- Does the test name describe behavior?
- Is setup minimal?
- Is the assertion meaningful?
- Does the test fail for the expected reason?

While implementing:

- Am I writing only enough code for this behavior?
- Am I keeping dependencies explicit?
- Am I avoiding unnecessary abstractions?

After green:

- Can I improve names?
- Can I reduce visibility?
- Can I remove duplication?
- Can I simplify the test?
- Does `mvn test` pass?

## Rule Of Thumb

Use TDD when it clarifies the next behavior.

Use a spike when you are still learning the shape of the problem.

Either way, do not move forward with important behavior untested.
