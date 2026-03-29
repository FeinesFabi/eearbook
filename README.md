# earbook

Starter scaffold for a Kotlin + Spring Boot + Thymeleaf + Tailwind audiobook assembly app.

## Prerequisites

- Java 21
- Gradle 8.14.3 via `mise` or the generated Gradle wrapper
- the standalone Tailwind CLI via `mise`
- `ffmpeg` and `ffprobe` on `PATH`

## Run

1. Install tool versions: `mise install`
2. Build Tailwind CSS: `mise exec -- ./gradlew buildCss`
3. Start the app: `mise exec -- ./gradlew bootRun`

The starter app serves a placeholder UI on `http://localhost:4200`.

## Tests

- Run backend tests: `mise exec -- ./gradlew test`

## Notes

- Persistence is intentionally scaffolded toward `JdbcTemplate` and explicit SQL, not Hibernate or Spring Data JPA.
- `job.yml` and test fixtures are included for the future implementation agent.
- `mise.toml` pins Java, Gradle, and the standalone Tailwind CLI for reproducible setup.
- Using `mise exec --` ensures Gradle runs under the pinned Java 21 toolchain even if the host shell defaults to a different JDK.
