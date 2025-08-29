# Spring SQL Solution – Auto Webhook Submitter

A minimal Spring Boot app that, on startup, generates a webhook + JWT token, selects the final SQL answer (Part 3), and submits it back to the returned webhook URL with the token in the `Authorization` header.

## What it does

1. `POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA` with your name, regNo, email.
2. Receives `{ "webhook": "<url>", "accessToken": "<jwt>" }`.
3. Prepares the final SQL (`finalQuery`) for **Part 3** (younger employees in same department).
4. `POST` to the **returned webhook URL** with:
   - Headers: `Authorization: <accessToken>`, `Content-Type: application/json`
   - Body: `{ "finalQuery": "…SQL…" }`
5. If the server expects `Bearer <token>`, the app auto-retries once with that format.

## Build

Requires Java 17+ and Maven.

```bash
mvn clean package
```

The JAR will be at:
```
target/spring-sql-solution-1.0.0.jar
```

## Run

Update your details in `src/main/resources/application.yml`:

```yaml
app:
  participant:
    name: "John Doe"
    regNo: "REG12347"
    email: "john@example.com"
```

Then run:

```bash
java -jar target/spring-sql-solution-1.0.0.jar
```

## Final SQL (Part 3)

```sql
SELECT 
    e1.EMP_ID,
    e1.FIRST_NAME,
    e1.LAST_NAME,
    d.DEPARTMENT_NAME,
    COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
FROM EMPLOYEE e1
JOIN DEPARTMENT d
  ON e1.DEPARTMENT = d.DEPARTMENT_ID
LEFT JOIN EMPLOYEE e2
  ON e1.DEPARTMENT = e2.DEPARTMENT
 AND e2.DOB > e1.DOB
GROUP BY
    e1.EMP_ID,
    e1.FIRST_NAME,
    e1.LAST_NAME,
    d.DEPARTMENT_NAME
ORDER BY e1.EMP_ID DESC;
```

## Upload to GitHub and produce RAW JAR link

1. Create a repo on GitHub named `spring-sql-solution`.
2. From the project directory:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/<your-username>/spring-sql-solution.git
   git branch -M main
   git push -u origin main
   ```
3. Build the JAR locally and add it to `release/` folder, commit & push.
   The raw link will be:
   ```
   https://raw.githubusercontent.com/<your-username>/spring-sql-solution/main/release/spring-sql-solution-1.0.0.jar
   ```

