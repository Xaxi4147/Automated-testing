package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class Test1_CreateAccount extends BaseTest {

    @Test
    public void createAccountTest() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // 1. Navigate to site
       // driver.get("https://ecommerce.tealiumdemo.com/");

        // 2. Click Account
        WebElement accountBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[text()='Account']")
                )
        );
        accountBtn.click();

        // 3. Click Register
        WebElement registerLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[text()='Register']")
                )
        );
        registerLink.click();

        // 4. WAIT until Register page actually loads (IMPORTANT FIX)
        wait.until(ExpectedConditions.urlContains("customer/account/create"));

        // 5. Check title
        Assert.assertEquals(
                driver.getTitle(),
                "Create New Customer Account",
                "Register page title is incorrect"
        );

        // 6. Fill in form fields
        driver.findElement(By.id("firstname")).sendKeys("Erdi");
        driver.findElement(By.id("lastname")).sendKeys("Demja");
        driver.findElement(By.id("email_address"))
                .sendKeys("erdi" + System.currentTimeMillis() + "@test.com");
        driver.findElement(By.id("password")).sendKeys("Test@12345");
        driver.findElement(By.id("confirmation")).sendKeys("Test@12345");

        // 7. Click Register button
        driver.findElement(By.xpath("//button[@title='Register']")).click();

        // 8. Verify success message
        WebElement successMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".success-msg span")
                )
        );

        Assert.assertTrue(
                successMsg.getText().contains("Thank you for registering"),
                "Success message not displayed"
        );

        // 9. Account → Log Out
        driver.findElement(By.xpath("//span[text()='Account']")).click();
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.linkText("Log Out")
                )
        ).click();
    }
}
