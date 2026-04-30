# Day 6: Dependency Injection With Constructors, Then Guice

## Goal

Clean up object creation and introduce Google Guice only after manual constructor injection is clear.

Today is about object graphs. Guice is a tool, not the lesson. The lesson is explicit dependencies and a single composition root.

## Application Thread

Day 6 wires the final app deliberately. By now the app has a CLI boundary, service layer, repository boundary, and JSON storage implementation. Manual constructor wiring should show the object graph first; Guice should then move that wiring into one application composition root.

Guice-related classes should exist only to assemble the runnable StudyLog app. They should not introduce new business behavior, and they should not leak into domain, service, or storage classes.

## What You Should Understand By The End

- What dependency injection means without a framework.
- Why constructor injection is the default choice.
- What a composition root is.
- How Guice binds interfaces to implementations.
- Why business classes should not call the Guice injector.
- How DI can clarify object creation or make it harder if overused.

## Read These First

- Guice wiki home: https://github.com/google/guice/wiki
- Guice Getting Started: https://github.com/google/guice/wiki/GettingStarted
- Guice Bindings: https://github.com/google/guice/wiki/Bindings
- Guice Scopes: https://github.com/google/guice/wiki/Scopes
- Maven dependency mechanism: https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html
- JUnit 5 User Guide: https://docs.junit.org/current/user-guide/

Read scopes lightly. For this course, understand why scopes exist, but do not design around them unless you have a concrete reason.

## Build Target

Refactor object creation so:

- Manual constructor wiring is clear first.
- Guice later creates the top-level application runner.
- `StudyLogRepository` is bound to the JSON-backed implementation.
- Business classes remain testable without Guice.

Purpose check for likely new types:

- A Guice module chooses concrete app dependencies, such as binding `StudyLogRepository` to JSON storage.
- A bootstrap or application factory creates the top-level runner.
- Domain and service classes remain useful if Guice is removed and constructors are called manually.

## Design Constraints

- Services should receive dependencies through constructors.
- Business classes should not call `Guice.createInjector`.
- Business classes should not accept `Injector` as a dependency.
- Guice setup should live near application configuration.
- Tests should still instantiate most objects directly.

## Best Practices

- Prefer constructor injection over field injection.
- Keep constructors boring and explicit.
- Bind interfaces only where an interface already represents a real boundary.
- Keep modules small.
- Use Guice at the application edge.
- Do not mock Guice.
- Avoid provider-heavy designs for now.

## SOLID Focus

Dependency Inversion Principle is the headline for Day 6. High-level application behavior should depend on meaningful abstractions, and low-level details should be chosen at the composition root.

Liskov Substitution Principle starts to matter once multiple repository implementations exist. An in-memory repository and a JSON repository should both satisfy the same contract from the service's point of view.

## Hints

- Before adding Guice, write down the object graph manually.
- If the object graph is still tiny, Guice may not feel necessary. That is useful information.
- The composition root is the place where concrete classes are chosen.
- Tests can use in-memory repositories without involving Guice.
- If adding Guice forces you to change domain objects, pause. That is probably the wrong direction.

## Exercises

1. Wire the app manually in `main` or a small bootstrap class.
2. Write down the dependencies needed to run the app.
3. Identify the first place where construction logic feels repetitive.
4. Add Guice as a dependency.
5. Create a Guice module for app wiring.
6. Bind the repository interface to a concrete implementation.
7. Request the top-level runner from the injector.
8. Keep service and domain tests Guice-free.

## Testing Guidance

Most tests should ignore Guice.

Test categories:

- Service tests instantiate dependencies directly.
- CLI tests can use fake or in-memory dependencies.
- Optional: one small wiring test proves Guice can create the top-level object.

Do not test Guice itself. Test your bindings only if a broken binding would otherwise surprise you at runtime.

## Common Traps

- Treating Guice as a service locator.
- Injecting `Injector`.
- Adding interfaces only because Guice can bind them.
- Moving construction decisions into business classes.
- Making tests slower or harder because every test uses Guice.
- Adding scopes before you need them.

## Self-Check

Answer these before moving on:

- What is constructor injection?
- What is a composition root?
- What problem did Guice solve in this app?
- What complexity did Guice add?
- Why should domain classes not know Guice exists?
- Could you remove Guice and still wire the app manually?

## Reflection

Write a short note:

- Did Guice make the object graph easier to understand?
- Where would plain constructors have been enough?
- What would you watch for in a larger Guice codebase?
