# Day 7: Testing Methodology and Test Design

## Goal

Improve the test suite so it describes behavior, not implementation details.

Today is about judgment. A senior engineer writes tests that make change safer without freezing the implementation.

## Application Thread

Day 7 makes the final app safer to change. The test suite should describe StudyLog behavior from the right level: domain invariants in domain tests, use cases in service tests, file behavior in storage tests, and user-facing command behavior in CLI tests.

Do not keep or add tests only because a class exists. A class, record, enum, or helper earns a direct test when it protects behavior the final app depends on. Otherwise, prefer testing through the public use case that gives the type its purpose.

## What You Should Understand By The End

- The difference between unit, integration, and end-to-end tests.
- Why domain tests should be fast and direct.
- Why state-based assertions are often better than interaction verification.
- When Mockito is useful.
- How parameterized tests reduce duplicated validation tests.
- How test names serve as documentation.

## Read These First

- JUnit 5 User Guide: https://docs.junit.org/current/user-guide/
- JUnit 5 parameterized tests: https://docs.junit.org/current/user-guide/#writing-tests-parameterized-tests
- JUnit 5 temporary directory extension: https://docs.junit.org/current/user-guide/#writing-tests-built-in-extensions-TempDirectory
- AssertJ documentation: https://assertj.github.io/doc/
- Mockito documentation: https://site.mockito.org/
- Mockito Javadocs: https://site.mockito.org/javadoc/current/org/mockito/Mockito.html
- Martin Fowler on test pyramids: https://martinfowler.com/articles/practical-test-pyramid.html

## Build Target

Review and improve the existing tests:

- Domain tests should be direct and fast.
- Service tests should use real or in-memory collaborators.
- Storage tests should use temporary files.
- CLI tests should capture output and exit codes.
- Mockito should appear only where collaboration matters.

Use the review to confirm that every tested type supports one of the final app flows:

- Create and list topics.
- Record study sessions with notes, tags, duration, and status.
- Persist and reload app state.
- Route CLI commands with useful errors.
- Generate weekly summaries.

## Design Constraints

- Do not add tests just to increase a number.
- Do not mock value objects.
- Do not mock records.
- Do not verify private methods.
- Do not assert every internal call order.
- Tests should fail for meaningful behavior changes.

## Best Practices

- Name tests after behavior.
- Arrange, act, and assert clearly.
- Prefer one behavior per test.
- Use parameterized tests for repeated input validation.
- Use AssertJ for readable collection and exception assertions.
- Use Mockito sparingly at boundaries.
- Delete tests that only verify implementation noise.

## SOLID Focus

Tests should support SOLID design without forcing it artificially. If a class is hard to test, ask whether it has too many responsibilities or depends directly on low-level details.

Mockito can reveal dependency inversion opportunities, but it can also hide poor design. Prefer real simple collaborators unless mocking clarifies a boundary.

## Hints

- If a test breaks during a harmless refactor, it may be overspecified.
- If a test passes while the app is visibly broken, it may be testing the wrong thing.
- If a test needs five mocks, the design may be too coupled.
- If a validation test repeats the same structure many times, parameterization may help.
- If a test name starts with `test`, it probably does not describe enough.

## Exercises

1. Review every test name.
2. Rename unclear tests.
3. Replace unnecessary mocks with real objects.
4. Add parameterized tests for invalid domain inputs.
5. Add integration coverage for JSON save and load.
6. Add CLI tests for output and exit codes.
7. Add one Mockito test only if there is a meaningful interaction boundary.
8. Remove or rewrite tests that duplicate implementation details.

## Testing Guidance

Use a layered testing strategy:

- Domain: pure unit tests.
- Service: mostly unit tests with in-memory repositories.
- Storage: integration tests with temporary files.
- CLI: boundary tests with controlled input/output.
- Full app: only a small number of smoke tests, if any.

Think in behavior, not classes. A class may need no direct test if its behavior is already covered through a clearer public API.

## Common Traps

- Mocking everything.
- Testing getters and setters with no behavior.
- Verifying call order unnecessarily.
- Creating brittle tests around exact formatting too early.
- Reusing one giant fixture in every test.
- Letting tests depend on the real current time.
- Letting tests depend on real user files.

## Self-Check

Answer these before moving on:

- Which tests would catch a broken domain rule?
- Which tests would catch broken persistence?
- Which tests are too coupled to implementation?
- When is Mockito better than a real in-memory object?
- What makes a test name useful?

## Reflection

Write a short note:

- Which test gave you the most confidence?
- Which test felt brittle?
- What production bug would your current tests fail to catch?
