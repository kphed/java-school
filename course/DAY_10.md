# Day 10: Packaging, Review, and Next Steps

## Goal

Package the app, review the codebase, and create a learning map for what comes next.

Today is about turning a learning project into something you can run, explain, and safely extend.

## Application Thread

Day 10 proves the course produced one cohesive StudyLog application, not ten disconnected exercises. The final app should let a user create topics, record study sessions with notes and tags, persist that data, list it through the CLI, and generate a weekly summary.

As you package and review the project, every production type should be easy to connect to that story. If a class, record, enum, interface, or helper cannot be tied to domain rules, use cases, CLI behavior, persistence, dependency wiring, or reporting, either remove it or write down the concrete next feature that will make it necessary.

## What You Should Understand By The End

- What Maven lifecycle phases do.
- What a JAR is.
- How dependencies are included or omitted.
- What dependency scopes mean.
- Why release hygiene matters even for small apps.
- How to review Java code for idiomatic design.
- What to study next after core Java.

## Read These First

- Maven lifecycle reference: https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
- Maven dependency mechanism: https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html
- Maven JAR Plugin: https://maven.apache.org/plugins/maven-jar-plugin/
- Maven Shade Plugin: https://maven.apache.org/plugins/maven-shade-plugin/
- SLF4J manual: https://www.slf4j.org/manual.html
- Logback manual: https://logback.qos.ch/manual/
- Google Java Style Guide: https://google.github.io/styleguide/javaguide.html

## Build Target

Finish the course with:

- Passing tests.
- A packaged application.
- A way to run the app outside the IDE.
- A short architecture note.
- A dependency review.
- A next-learning plan.

The final review should also include a purpose audit:

- Keep types that support current app behavior.
- Keep small extension points only when a later course step or documented next feature clearly needs them.
- Remove speculative abstractions that make the app harder to explain.

## Design Constraints

- Do not introduce a large framework on the final day.
- Do not rewrite the app while packaging it.
- Do not hide failing tests.
- Do not add logging everywhere just because logging exists.
- Keep the architecture note honest and short.

## Best Practices

- Treat `mvn test` as the minimum verification.
- Use `mvn package` to create the build artifact.
- Understand whether your JAR includes dependencies.
- Keep dependency scopes intentional.
- Prefer SLF4J for logging APIs if logging is needed.
- Keep command-line output for user-facing messages.
- Keep logs for diagnostic information.

## SOLID Focus

Review SOLID at the whole-application level:

- Does each package have a clear responsibility?
- Do domain rules avoid depending on app, storage, or Guice details?
- Are interfaces small and justified?
- Can repository implementations be substituted without surprising the service?
- Are low-level choices made at the application edge?

The goal is not theoretical purity. The goal is code you can explain, test, and change safely.

## Hints

- A normal JAR may not include dependencies.
- A shaded or fat JAR can include dependencies, but it adds build configuration.
- If packaging becomes distracting, first prove the app runs through Maven.
- Dependency scope affects when a dependency is available.
- Test dependencies should not be needed by production code.
- Your architecture note should explain dependency direction, not every class.

## Exercises

1. Run the full test suite.
2. Package the app.
3. Try running the packaged artifact.
4. Inspect `target/`.
5. Review every dependency in `pom.xml`.
6. Confirm test libraries are test-scoped.
7. Review public classes and methods.
8. Write a short architecture note.
9. Write a next-learning plan.
10. Add run instructions to the project README if they are missing.

## Testing Guidance

Final verification should include:

- Full unit and integration tests.
- Manual smoke test of core commands.
- Manual check that persisted data survives app restarts.
- Manual check that invalid commands fail clearly.

Do not rely only on manual testing. Do not rely only on unit tests. Use both at the right level.

## Common Traps

- Assuming a JAR is executable without checking its manifest and dependencies.
- Shipping test dependencies as production dependencies.
- Adding a logging facade but still using print statements for diagnostics everywhere.
- Treating code coverage percentage as proof of quality.
- Writing an architecture note that describes file names but not design decisions.
- Jumping to Spring before understanding the object graph you already built.

## Self-Check

Answer these before considering the course complete:

- What does `mvn test` do?
- What does `mvn package` do?
- What is inside `target/`?
- Which dependencies are production dependencies?
- Which dependencies are test-only?
- How do you run the app outside the IDE?
- What are the main package boundaries?
- What would be the next feature you can add safely?

## Final Review Checklist

Review the whole codebase for:

- Domain rules enforced near object creation.
- No domain dependency on CLI, files, Jackson, or Guice.
- Constructor injection for dependencies.
- Clear repository boundary.
- Safe collection handling.
- Deterministic time tests.
- Temporary directories for file tests.
- Useful error messages.
- Readable test names.
- No unnecessary abstractions.

## Next Learning Path

After the course, study in this order:

1. Picocli for better CLI parsing.
2. Spotless or another formatter for consistent style.
3. JDBC and SQLite or Postgres basics.
4. Testcontainers for database-backed integration tests.
5. Spring Boot after you understand constructor injection and boundaries.
6. Java concurrency basics, especially executors and virtual threads.

## Reflection

Write a short note:

- What Java concept changed how you design code?
- What still feels mechanical?
- Which part of the app are you most confident changing?
- Which part would you refactor next?
