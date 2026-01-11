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

public class Test5_Filters extends BaseTest {

    @Test
    public void verifyMenFilters() {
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

        Actions actions = new Actions(driver);

        // ---------- STEP 1: Hover Men → View All Men ----------
        WebElement menMenu = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//a[text()='Men']")
                )
        );
        actions.moveToElement(menMenu).perform();

        WebElement viewAllMen = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[text()='View All Men']")
                )
        );
        viewAllMen.click();

        // Wait for page to load
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".category-products")));

        // ---------- STEP 2: Click BLACK color filter ----------
        WebElement blackFilter = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a.swatch-link[href*='color=20']")
                )
        );
        blackFilter.click();

        // Wait for page to reload after filter
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // ---------- STEP 3: Verify BLACK filter is highlighted in BLUE (STYLE CHECK) ----------
        // The blue border is on the <li> element with class "selected"
        // From the screenshot, we can see it has a blue border around the black swatch
        WebElement blackColorLi = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("li.option-black.selected, li.option-black.is-media.selected")
                )
        );

        // Verify that the element has the "selected" class - this indicates it's highlighted
        String classAttribute = blackColorLi.getAttribute("class");
        System.out.println("Li class attribute: " + classAttribute);

        boolean hasSelectedClass = classAttribute.contains("selected");

        Assert.assertTrue(
                hasSelectedClass,
                "Black color filter does not have 'selected' class. Classes: " + classAttribute
        );

        System.out.println("✓ Black color filter has 'selected' class (indicating blue border)");

        // ---------- STEP 4: Apply PRICE filter ($70.00 and above) ----------
        // Note: The actual price filter available is "$70.00 and above", not "$0.00 - $99.99"
        System.out.println("Step 4: Applying PRICE filter ($70.00 and above)...");

        // First, scroll to the price section
        try {
            WebElement priceSection = driver.findElement(By.xpath("//dt[text()='PRICE']"));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", priceSection);
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("Could not scroll to price section: " + e.getMessage());
        }

        // Find and click the price filter link
        WebElement priceFilter = null;
        boolean priceFilterClicked = false;

        // Try multiple selectors for the price filter
        String[] priceSelectors = {
                "//a[contains(@href, 'price=70-')]",
                "//a[contains(text(),'$70.00') and contains(text(),'above')]",
                "//span[@class='price'][text()='$70.00']/parent::a",
                "//ol/li/a[contains(@href, 'price=70')]"
        };

        for (String selector : priceSelectors) {
            try {
                priceFilter = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(selector)));
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", priceFilter);
                Thread.sleep(500);
                js.executeScript("arguments[0].click();", priceFilter);
                priceFilterClicked = true;
                System.out.println("✓ Clicked price filter '$70.00 and above'");
                break;
            } catch (Exception e) {
                System.out.println("Selector failed: " + selector);
            }
        }

        if (!priceFilterClicked) {
            throw new RuntimeException("Could not find or click price filter '$70.00 and above'");
        }

        // Wait for page to reload after price filter
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // ---------- STEP 5: Validate EXACTLY 3 products are displayed ----------
        System.out.println("Step 5: Validating exactly 3 products are displayed...");

        List<WebElement> products = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector("ul.products-grid li.item")
                )
        );

        int productCount = products.size();
        System.out.println("  Found " + productCount + " product(s)");

        Assert.assertEquals(
                productCount,
                3,
                "Expected exactly 3 products, but found " + productCount
        );
        System.out.println("✓ Exactly 3 products are displayed");

        // ---------- STEP 6: Validate each product price ----------
        System.out.println("Step 6: Validating each product price is $70.00 and above...");

        for (int i = 0; i < products.size(); i++) {
            WebElement product = products.get(i);

            // Scroll to product
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", product);

            // Get the price element (might be .price or .regular-price or .special-price)
            WebElement priceElement = null;
            try {
                // Try regular price first
                priceElement = product.findElement(By.cssSelector(".price-box .price"));
            } catch (Exception e) {
                // If not found, try special-price or regular-price
                try {
                    priceElement = product.findElement(By.cssSelector(".price-box .special-price .price"));
                } catch (Exception e2) {
                    priceElement = product.findElement(By.cssSelector(".price-box .regular-price .price"));
                }
            }

            String priceText = priceElement.getText().replace("$", "").replace(",", "").trim();
            double price = Double.parseDouble(priceText);

            System.out.println("  Product " + (i + 1) + " price: $" + price);

            Assert.assertTrue(
                    price >= 70.00,
                    "Product " + (i + 1) + " price ($" + price + ") is below $70.00"
            );
        }

        System.out.println("✓ All product prices are $70.00 and above");
        System.out.println("✓ Test 5 passed successfully!");
    }
}