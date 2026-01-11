package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get("https://ecommerce.tealiumdemo.com/");

        handleConsentPopup();
    }

    /**
     * Handles the GDPR consent popup (Opt-In + Submit)
     * Safe: will NOT fail if popup is missing
     */
    private void handleConsentPopup() {
        try {
            // Wait for Opt-In radio button
            WebElement optIn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.id("privacy_pref_optin")
                    )
            );
            optIn.click();

            // Click Submit button
            WebElement submitBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.id("consent_prompt_submit")
                    )
            );
            submitBtn.click();

            // Wait until popup disappears
            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            By.id("consent_prompt_submit")
                    )
            );

        } catch (TimeoutException ignored) {
            // Popup not shown → continue test normally
        }
    }

   /* @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (ITestResult.FAILURE == result.getStatus() && driver != null) {
                takeScreenshot(result.getName());
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }*/

    private void takeScreenshot(String testName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);

            File destDir = new File("screenshots");
            if (!destDir.exists()) {
                destDir.mkdirs();
            }

            File destination = new File(destDir, testName + ".png");
            FileUtils.copyFile(source, destination);
        } catch (IOException | WebDriverException ignored) {
        }
    }
}
