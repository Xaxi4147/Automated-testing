package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;

public class Test3_HoverWomen extends BaseTest {

    @Test
    public void verifyHoverStyleOnWomenProducts() {

        // ---------- PRECONDITION: LOGIN ----------
        HomePage homePage = new HomePage(driver);
        LoginPage loginPage = new LoginPage(driver);

        homePage.openLoginPage();
        loginPage.login("erdi@test.com", "Test@12345");

        Assert.assertTrue(
                driver.findElement(By.cssSelector(".welcome-msg")).isDisplayed(),
                "User is not logged in"
        );

        Actions actions = new Actions(driver);

        // ---------- STEP 1: Hover Women → View All Women ----------
        WebElement womenMenu = wait.until(
                driver -> driver.findElement(By.xpath("//a[text()='Women']"))
        );
        actions.moveToElement(womenMenu).perform();

        WebElement viewAllWomen = wait.until(
                driver -> driver.findElement(By.xpath("//a[text()='View All Women']"))
        );
        viewAllWomen.click();

        // ---------- STEP 2: Locate first product IMAGE ----------
        WebElement productImage = wait.until(
                driver -> driver.findElement(
                        By.cssSelector("ul.products-grid li.item .product-image img")
                )
        );

        // ---------- STEP 3: Capture BORDER COLOR BEFORE hover ----------
        String borderBefore = productImage.getCssValue("border-color");

        // ---------- STEP 4: Hover over product ----------
        actions.moveToElement(productImage).pause(800).perform();

        // ---------- STEP 5: Capture BORDER COLOR AFTER hover ----------
        String borderAfter = productImage.getCssValue("border-color");

        // ---------- ASSERT ----------
        Assert.assertNotEquals(
                borderBefore,
                borderAfter,
                "Product border color did not change on hover"
        );
    }
}
