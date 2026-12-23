# Simplify Money QA — Kuber.ai Deep Think Mode Automation

## Approach
- Uses Selenium WebDriver (Java 17 + JUnit 5 + Maven) with explicit `WebDriverWait` timeouts to handle Deep Think reasoning latency.
- Toggles Deep Think mode (when available), submits a QnA prompt, verifies non-empty response rendering, and saves a screenshot under `target/evidence/deep-think-qna.png`.
- Locators in `KuberDeepThinkQnaTest.java` are parameterized/isolated so they can be updated without changing test flow logic.

## Prerequisites & Execution
- Java 17+ and Maven 3.9+
- Google Chrome installed (Selenium Manager resolves matching driver binaries on supported environments)

Run locally:
```bash
mvn test -Dkuber.url="https://<actual-kuber-url>" -Dqna.prompt="<your-question>"
