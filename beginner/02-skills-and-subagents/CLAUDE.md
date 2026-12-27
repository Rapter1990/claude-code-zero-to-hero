# Booking API

## Project
- Java 25, Spring Boot 3.5.7, Maven, JUnit 5 and MockMvc.
- In-memory REST booking service. No external database.
- Run all checks with `mvn clean verify`; run the app with `mvn spring-boot:run`.

## Engineering rules
- Keep HTTP mapping in controllers and business rules in services.
- Preserve public endpoints and response contracts unless the task explicitly changes them.
- Use constructor injection, records for immutable data, and explicit validation.
- Add tests for new behavior, including failures and edge cases.
- Inspect the existing implementation before proposing changes.
- Do not change build dependencies or CI configuration without explaining why and receiving approval.
- Never commit, push, deploy, or access secrets without separate approval.
- Report commands actually executed, their exit status, and any checks not run. Never invent results.

- Cancellation is idempotent: repeated requests return the same cancelled booking.
- Use an atomic per-booking update in the in-memory repository; service owns state transition rules.
