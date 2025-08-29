# Bajaj Finserv Health | Qualifier 1 | Java (Spring Boot)

This project implements the required flow:

- On startup, sends a POST request to generate a webhook.
- Uses the response's `accessToken` (and webhook URL if present).
- Resolves the SQL question **outside** the code (paste your final SQL into `src/main/resources/final-sql.sql` or set `app.final-sql`).
- Submits the `finalQuery` to the webhook URL with JWT in the `Authorization` header.

> The exam PDF shows both a dynamic webhook URL and a static submit URL.
> This app prefers the dynamic webhook if returned, else falls back to the static one.

## Quick start

Requirements: Java 17+ and Maven.

```bash
# 1) Configure your details
cp src/main/resources/application-example.yml src/main/resources/application.yml
# edit application.yml with your name/regNo/email and (optionally) final SQL

# 2) (Option A) Put your SQL in the file
echo "SELECT 1;" > src/main/resources/final-sql.sql

# 3) Build
./mvnw clean package

# 4) Run
java -jar target/bfh-java-webhook-solution-0.0.1-SNAPSHOT.jar
```

The app will log the generated webhook and send the final query.

## Configuration

`src/main/resources/application-example.yml`:

```yaml
app:
  candidate:
    name: "John Doe"
    regNo: "REG12347"
    email: "john@example.com"
  submit:
    staticWebhook: "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA"
  final-sql: ""   # optional; if empty the app will read src/main/resources/final-sql.sql
logging:
  level:
    root: INFO
    com.example.bfh: DEBUG
```

You may place your answer in either `app.final-sql` or in `src/main/resources/final-sql.sql`.
If both are present, `app.final-sql` wins.

## What about solving the SQL?

The problem statements are distributed via Google Drive per the PDF. Because those are not
part of this repository, this project focuses on **orchestration** (webhook + JWT auth + submit).
Paste your computed SQL query into the configured location, and the app will submit it automatically.

## Packaging

- `./mvnw -v` — ensures Maven wrapper is using Java 17+.
- `./mvnw clean package` produces `target/bfh-java-webhook-solution-0.0.1-SNAPSHOT.jar`.

## GitHub submission checklist

- Push the whole repo to a public GitHub repository.
- Ensure the built JAR is also uploaded (or attach a GitHub Release asset).
- Provide a **raw** downloadable link to the JAR in your form submission (e.g., GitHub Releases URL).

## Notes

- Authorization header: the exam text shows `Authorization: <accessToken>`. If the returned token
  doesn't already start with `Bearer`, this app sends it as-is (no `Bearer` prefix), per instructions.
- If the API fails or you're offline, the app logs a clear error and exits gracefully.
