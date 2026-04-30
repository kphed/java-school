# Day 9: Reporting, Dates, and Time

## Goal

Generate weekly study summaries.

Today you learn Java's modern date/time API and the testing habit that matters most for time-based code: inject time instead of reading it from everywhere.

## Application Thread

Day 9 completes the `summary weekly` command introduced earlier. Timestamps, status, and aggregation are not extra modeling exercises; they let the final app answer a user question: "What did I study this week?"

Any new reporting type should make that user flow clearer. Calculation objects should produce structured summary data. Formatting code should turn that data into CLI text. Time-related dependencies such as `Clock` exist so the same behavior can be tested deterministically.

## What You Should Understand By The End

- The difference between `Instant`, `LocalDate`, `ZoneId`, and `Duration`.
- Why time zones matter even in a CLI app.
- Why `Clock` is a dependency.
- How to group, sort, and aggregate data.
- How to make time-based tests deterministic.

## Read These First

- `java.time` package docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/package-summary.html
- `Instant` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Instant.html
- `LocalDate` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/LocalDate.html
- `ZoneId` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/ZoneId.html
- `Duration` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Duration.html
- `Clock` API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html
- Stream collectors API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Collectors.html
- Comparator API docs: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html

## Build Target

Add weekly summary behavior:

- Show total minutes studied this week.
- Show minutes per topic.
- Show completed versus planned sessions.
- Sort topics by total minutes descending.
- Support deterministic tests around week boundaries.

Purpose check for likely new types:

- A summary service or calculator turns stored sessions into weekly totals.
- A summary result object carries totals without knowing about console formatting.
- A formatter or CLI path renders the result for `studylog summary weekly`.
- `Clock` is injected only where current time is genuinely needed.

## Design Constraints

- Do not call the system clock deep inside business logic.
- Do not use legacy `Date` or `Calendar`.
- Decide what "week" means for this app.
- Keep formatting separate from summary calculation where practical.
- Tests must not depend on the real current date.

## Best Practices

- Use `Instant` for a point on the timeline.
- Use `LocalDate` for a calendar date without time-of-day.
- Use `ZoneId` when converting between an instant and a local date.
- Use `Duration` for elapsed time.
- Inject `Clock` wherever "now" is needed.
- Sort explicitly when output order matters.
- Keep reporting models small and immutable.

## SOLID Focus

Dependency Inversion Principle applies to time. Code that needs "now" should depend on `Clock`, not directly on the system clock.

Single Responsibility Principle applies to reporting. Summary calculation and summary text formatting are different reasons to change, so keep them separate when the code starts to grow.

## Hints

- "This week" requires a time zone.
- A session timestamp as an `Instant` is usually safer than local date-time for storage.
- A weekly summary can be a separate result object rather than formatted text.
- Formatting belongs close to the CLI.
- Aggregation can be done with loops or streams. Pick the clearer option.
- Boundary tests should include sessions just before and just after the week.

## Exercises

1. Add a timestamp to study sessions.
2. Decide how existing tests create deterministic timestamps.
3. Introduce `Clock` where current time is needed.
4. Define how a week starts.
5. Compute total minutes for the selected week.
6. Compute minutes per topic.
7. Count completed versus planned sessions.
8. Sort topic summaries by minutes descending.
9. Format summary output for the CLI.

## Testing Guidance

Time tests should use fixed time.

Test categories:

- Session inside selected week is included.
- Session before selected week is excluded.
- Session after selected week is excluded.
- Topic totals are grouped correctly.
- Topics are sorted by total minutes.
- Completed and planned counts are correct.
- Tests pass regardless of the actual day they run.

## Common Traps

- Calling `Instant.now()` inside domain logic.
- Forgetting that date boundaries depend on time zone.
- Sorting by topic name when the requirement says minutes.
- Combining calculation and formatting so tightly that testing becomes hard.
- Using `LocalDateTime` when you need a real moment in time.
- Writing tests that pass only during the current week.

## Self-Check

Answer these before moving on:

- Why is time a dependency?
- What is the difference between `Instant` and `LocalDate`?
- Why does "this week" need a `ZoneId`?
- Where should summary calculation live?
- Where should summary text formatting live?
- How do your tests avoid the real system clock?

## Reflection

Write a short note:

- What time bug did you prevent with `Clock`?
- Did streams or loops make aggregation clearer?
- What would change if users could choose their own time zone?
