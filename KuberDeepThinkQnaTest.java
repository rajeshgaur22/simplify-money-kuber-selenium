package com.simplifymoney.qa;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KuberDeepThinkQnaTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // Replace with the actual Kuber.ai URL and selectors after inspecting the DOM
    private static final String BASE_URL = System.getProperty("kuber.url", "https://kuber.ai");
    private static final By DEEP_THINK_TOGGLE = By.cssSelector("[data-testid='deep-think-toggle'], button[aria-label*='Deep Think']");
    private static final By PROMPT_INPUT = By.cssSelector("textarea, [contenteditable='true']");
    private static final By RESPONSE_CONTAINER = By.cssSelector("[data-testid='assistant-response'], .response-content");

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(90));
    }

    @Test
    void verifyDeepThinkModeQnaFlow() throws IOException {
        driver.get(BASE_URL);

        // 1. Enable Deep Think Mode if present
        var toggles = driver.findElements(DEEP_THINK_TOGGLE);
        if (!toggles.isEmpty()) {
            WebElement toggle = toggles.get(0);
            toggle.click();
        }

        // 2. Submit a QnA prompt
        String question = System.getProperty(
                "qna.prompt",
                "Compare SIP vs lump sum investing in volatile markets and state the most balanced choice."
        );
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(PROMPT_INPUT));
        input.click();
        input.sendKeys(question);
        input.sendKeys(Keys.ENTER);

        // 3. Wait for a non-empty response
        WebElement response = wait.until(ExpectedConditions.visibilityOfElementLocated(RESPONSE_CONTAINER));
        wait.until(d -> !response.getText().trim().isEmpty());

        String answerText = response.getText().trim();
        assertFalse(answerText.isBlank(), "Expected a non-empty Deep Think answer");
        assertTrue(answerText.length() > 20, "Expected substantive answer content");

        // 4. Capture evidence screenshot for submission
        Path outDir = Path.of("target/evidence");
        Files.createDirectories(outDir);
        File shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(shot.toPath(), outDir.resolve("deep-think-qna.png"), StandardCopyOption.REPLACE_EXISTING);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
