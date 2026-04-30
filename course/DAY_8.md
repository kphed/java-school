# Day 8: Idiomatic Java Refactoring

## Goal

Refactor the app for clarity, small methods, better names, and better boundaries.

Today you are not adding features. You are improving the shape of the code while keeping behavior stable.

## Application Thread

Day 8 is the cohesion checkpoint. The app should now have enough real behavior to judge whether each class, record, enum, interface, and helper has earned its place.

Keep types that support a final StudyLog flow: domain modeling, use cases, CLI routing, persistence, dependency wiring, or reporting. Remove, inline, rename, or postpone types that exist only because they seemed theoretically useful. Refactoring should make the final app easier to explain, not more abstract.

## What You Should Understand By The End

- How to refactor safely with tests.
- How Java visibility can reduce accidental API surface.
- How records, classes, and interfaces should be re-evaluated after real usage.
- Why duplicated validation is a design smell.
- Why simple names beat comments.
- Why "Java-like" does not mean pattern-heavy.

## Read These First

- Java access control tutorial: https://docs.oracle.com/javase/tutorial/java/javaOO/accesscontrol.html
- Java classes tutorial: https://docs.oracle.com/javase/tutorial/java/javaOO/classes.html
- Java records guide: https://docs.oracle.com/en/java/javase/21/language/records.html
- Java sealed classes guide: https://docs.oracle.com/en/java/javase/21/language/sealed-classes-and-interfaces.html
- Refactoring catalog: https://refactoring.com/catalog/
- Google Java Style Guide: https://google.github.io/styleguide/javaguide.html

Treat the style guide as a reference, not a replacement for local consistency.

## Build Target

Improve the codebase without changing user-visible behavior.

Focus areas:

- Duplicated validation.
- Long methods.
- Unclear names.
- Overly public classes or methods.
- Leaky collection handling.
- Unnecessary interfaces.
- Tests that resist refactoring.

Purpose check while refactoring:

- Records should model stable value concepts such as IDs and tags.
- Classes should own lifecycle, behavior, or mutable/invariant-rich state.
- Interfaces should mark real boundaries such as storage, not every implementation detail.
- Helpers should reduce real duplication without becoming generic dumping grounds.

## Design Constraints

- Do not combine refactoring with new features.
- Run tests after small changes.
- Avoid broad rewrites.
- Preserve behavior unless you intentionally discover a bug.
- If you discover a bug, add a regression test before fixing it.

## Best Practices

- Make classes package-private unless external access is needed.
- Prefer clear method names over comments.
- Keep comments for non-obvious decisions.
- Move behavior toward the data and invariants it protects.
- Keep services focused on use cases.
- Keep repositories focused on persistence.
- Prefer boring code that is easy to change.

## SOLID Focus

Day 8 is the explicit SOLID review day.

- Single Responsibility: each class has one clear reason to change.
- Open/Closed: extension points exist only where change is likely.
- Liskov Substitution: implementations honor interface contracts.
- Interface Segregation: interfaces stay small and caller-focused.
- Dependency Inversion: high-level rules do not depend on low-level details.

Use these as questions during review, not as commands to add more files.

## Hints

- If two constructors repeat the same normalization rule, consider a value object or helper close to the domain.
- If a method needs many pieces of data from another object, maybe the behavior belongs on that object.
- If an interface has one implementation and no boundary value, it may be premature.
- If an interface marks storage or external I/O, it is probably useful.
- If a class is public only because the IDE generated it that way, reconsider.
- If a test fails after renaming a private helper, the test is probably too close to implementation.

## Exercises

1. Run the full test suite.
2. Find the three longest methods.
3. Find duplicated validation.
4. Review every public class.
5. Review every public method.
6. Make visibility more restrictive where safe.
7. Replace unclear booleans with clearer concepts if needed.
8. Remove comments that restate code.
9. Add comments only for real design decisions.
10. Run tests after each small refactor.

## Testing Guidance

During refactoring, tests are your safety net.

Good refactoring workflow:

- Start with passing tests.
- Make one small change.
- Run focused tests.
- Run full tests.
- Commit or checkpoint mentally.
- Repeat.

If tests make refactoring painful, inspect whether the tests know too much about implementation.

## Common Traps

- Refactoring and adding features at the same time.
- Creating abstract base classes too early.
- Adding factories because factories feel enterprise.
- Overusing static helpers.
- Making everything public for convenience.
- Keeping bad names because changing them feels tedious.
- Trusting manual testing instead of running the suite.

## Self-Check

Answer these before moving on:

- Which classes truly need to be public?
- Which abstractions earned their place?
- Which abstractions can be removed?
- Where is each domain rule enforced?
- Which tests protected the refactor?
- Which tests got in the way?

## Reflection

Write a short note:

- What got simpler?
- What got smaller?
- Which Java habit now feels more natural?
- Where did you almost over-engineer?
