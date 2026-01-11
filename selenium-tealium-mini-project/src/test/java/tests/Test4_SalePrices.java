package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;

import java.util.List;

public class Test4_SalePrices extends BaseTest {

    @Test
    public void verifySaleProductPricesStyle() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // ---------- PRECONDITION: LOGIN ----------
        HomePage homePage = new HomePage(driver);
        LoginPage loginPage = new LoginPage(driver);

        homePage.openLoginPage();
        loginPage.login("erdi@test.com", "Test@12345");

        Assert.assertTrue(
                driver.findElement(By.cssSelector(".welcome-msg")).isDisplayed(),
                "User is not logged in"
        );
        System.out.println("✓ User logged in successfully");

        Actions actions = new Actions(driver);

        // ---------- STEP 1: Hover Sale → View All Sale ----------
        System.out.println("Step 1: Hovering over Sale menu...");

        WebElement saleMenu = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[text()='Sale']"))
        );
        actions.moveToElement(saleMenu).perform();

        // Wait for submenu to appear
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WebElement viewAllSale = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='View All Sale']"))
        );
        viewAllSale.click();
        System.out.println("✓ Clicked 'View All Sale'");

        // Wait for sale page to load
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".category-products")));

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // ---------- STEP 2: Locate all product items ----------
        System.out.println("Step 2: Finding sale products...");

        List<WebElement> products = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector("ul.products-grid li.item")
                )
        );

        System.out.println("Found " + products.size() + " sale products");
        Assert.assertTrue(products.size() > 0, "No sale products found");

        // ---------- STEP 3: Validate price styles for each product ----------
        System.out.println("Step 3: Validating price styles...");

        int productsWithDiscount = 0;

        for (int i = 0; i < products.size(); i++) {
            WebElement product = products.get(i);

            // Scroll to product
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", product);

            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            List<WebElement> oldPrices = product.findElements(By.cssSelector("p.old-price .price"));
            List<WebElement> specialPrices = product.findElements(By.cssSelector("p.special-price .price"));

            // Only validate products that actually have discounts (both old and special price)
            if (oldPrices.size() > 0 && specialPrices.size() > 0) {
                productsWithDiscount++;

                System.out.println("\n  Product " + (i + 1) + " (with discount):");

                WebElement oldPrice = oldPrices.get(0);
                WebElement specialPrice = specialPrices.get(0);

                // Get CSS properties
                String oldColor = oldPrice.getCssValue("color");
                String oldDecoration = oldPrice.getCssValue("text-decoration");
                String oldDecorationLine = oldPrice.getCssValue("text-decoration-line");

                String specialColor = specialPrice.getCssValue("color");
                String specialDecoration = specialPrice.getCssValue("text-decoration");
                String specialDecorationLine = specialPrice.getCssValue("text-decoration-line");

                System.out.println("    Old Price: " + oldPrice.getText());
                System.out.println("      Color: " + oldColor);
                System.out.println("      Text-decoration: " + oldDecoration);
                System.out.println("      Text-decoration-line: " + oldDecorationLine);

                System.out.println("    Special Price: " + specialPrice.getText());
                System.out.println("      Color: " + specialColor);
                System.out.println("      Text-decoration: " + specialDecoration);
                System.out.println("      Text-decoration-line: " + specialDecorationLine);

                // ---------- VERIFY OLD PRICE STRIKETHROUGH ----------
                boolean hasStrikethrough = oldDecoration.contains("line-through") ||
                        oldDecorationLine.contains("line-through");

                Assert.assertTrue(
                        hasStrikethrough,
                        "Product " + (i + 1) + ": Old price is not strikethrough. Decoration: " + oldDecoration
                );
                System.out.println("      ✓ Old price has strikethrough");

                // ---------- VERIFY OLD PRICE IS GREY ----------
                // Grey colors typically have RGB values where R, G, B are similar (e.g., 128,128,128)
                // Common grey values: rgb(128, 128, 128), rgb(160, 160, 160), rgb(136, 136, 136)
                boolean isGrey = oldColor.contains("128") ||
                        oldColor.contains("136") ||
                        oldColor.contains("160") ||
                        oldColor.contains("153, 153, 153") ||
                        oldColor.contains("119, 119, 119");

                Assert.assertTrue(
                        isGrey,
                        "Product " + (i + 1) + ": Old price is not grey. Color: " + oldColor
                );
                System.out.println("      ✓ Old price is grey");

                // ---------- VERIFY SPECIAL PRICE NO STRIKETHROUGH ----------
                boolean noStrikethrough = !specialDecoration.contains("line-through") &&
                        !specialDecorationLine.contains("line-through");

                Assert.assertTrue(
                        noStrikethrough,
                        "Product " + (i + 1) + ": Special price should not be strikethrough. Decoration: " + specialDecoration
                );
                System.out.println("      ✓ Special price has no strikethrough");

                // ---------- VERIFY SPECIAL PRICE IS BLUE ----------
                // Blue in Tealium: typically rgb(51, 153, 204) or similar blue tones
                boolean isBlue = specialColor.contains("51, 153, 204") ||
                        specialColor.contains("0, 153") ||
                        specialColor.contains("51") ||
                        specialColor.contains("66, 139, 202");

                Assert.assertTrue(
                        isBlue,
                        "Product " + (i + 1) + ": Special price is not blue. Color: " + specialColor
                );
                System.out.println("      ✓ Special price is blue");
            } else {
                System.out.println("\n  Product " + (i + 1) + ": No discount (skipped)");
            }
        }

        System.out.println("\n✓ Validated " + productsWithDiscount + " products with discounts");
        Assert.assertTrue(
                productsWithDiscount > 0,
                "No products with discounts found on the sale page!"
        );

        System.out.println("✓ Test 4 passed successfully!");
    }
}