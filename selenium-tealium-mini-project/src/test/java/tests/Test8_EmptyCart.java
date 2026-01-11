package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class Test8_EmptyCart extends BaseTest {

    @Test
    public void emptyShoppingCart() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // ---------- LOGIN ----------
        driver.get("https://ecommerce.tealiumdemo.com/customer/account/login/");

        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
        emailInput.sendKeys("erdi@test.com");

        WebElement passwordInput = driver.findElement(By.id("pass"));
        passwordInput.sendKeys("Test@12345");

        WebElement loginBtn = driver.findElement(By.id("send2"));
        loginBtn.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".welcome-msg")));
        System.out.println("✓ User logged in successfully");

        // ---------- PRECONDITION: Navigate to shopping cart ----------
        driver.get("https://ecommerce.tealiumdemo.com/checkout/cart/");

        // Wait for cart page to load
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("body")));

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Check if cart has items or is empty
        boolean cartIsEmpty = false;
        try {
            WebElement emptyMessage = driver.findElement(By.xpath("//*[contains(text(),'You have no items in your shopping cart')]"));
            if (emptyMessage.isDisplayed()) {
                cartIsEmpty = true;
                System.out.println("⚠ Cart is already empty. Skipping deletion steps.");
            }
        } catch (Exception e) {
            // Cart has items, proceed with test
            System.out.println("✓ Cart has items, proceeding with deletion...");
        }

        if (!cartIsEmpty) {
            // Get initial count of items in cart
            List<WebElement> initialItems = driver.findElements(By.cssSelector("table#shopping-cart-table tbody tr"));
            int itemCount = initialItems.size();
            System.out.println("Initial number of items in cart: " + itemCount);

            // ---------- DELETE ITEMS ONE BY ONE ----------
            while (itemCount > 0) {
                System.out.println("\n--- Deleting item " + (initialItems.size() - itemCount + 1) + " ---");

                // Wait a bit for any animations/updates
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // Find all current cart items (re-find each time as DOM changes)
                List<WebElement> currentItems = wait.until(
                        ExpectedConditions.presenceOfAllElementsLocatedBy(
                                By.cssSelector("table#shopping-cart-table tbody tr")
                        )
                );

                int currentCount = currentItems.size();
                System.out.println("Current items in cart: " + currentCount);

                // Find the first delete button
                WebElement firstItem = currentItems.get(0);

                // Scroll to the item
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", firstItem);

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // Find and click the delete button for the first item
                WebElement deleteButton = firstItem.findElement(
                        By.cssSelector("a.btn-remove, a.btn-remove2, a[title='Remove item']")
                );

                System.out.println("Clicking delete button...");
                js.executeScript("arguments[0].click();", deleteButton);

                // Wait for the item to be deleted (page might reload or update via AJAX)
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // Check if cart is now empty
                try {
                    WebElement emptyMessage = driver.findElement(
                            By.xpath("//*[contains(text(),'You have no items in your shopping cart')]")
                    );
                    if (emptyMessage.isDisplayed()) {
                        System.out.println("✓ Cart is now empty!");
                        cartIsEmpty = true;
                        break;
                    }
                } catch (Exception e) {
                    // Cart still has items, continue
                }

                // Verify that the number of items decreased by 1
                List<WebElement> itemsAfterDelete = driver.findElements(
                        By.cssSelector("table#shopping-cart-table tbody tr")
                );
                int newCount = itemsAfterDelete.size();

                System.out.println("Items after deletion: " + newCount);

                Assert.assertEquals(
                        newCount,
                        currentCount - 1,
                        "Item count did not decrease by 1. Expected: " + (currentCount - 1) + ", Found: " + newCount
                );

                System.out.println("✓ Item successfully deleted. Count decreased from " + currentCount + " to " + newCount);

                itemCount = newCount;
            }
        }

        // ---------- VERIFY CART IS EMPTY ----------
        System.out.println("\n--- Verifying cart is empty ---");

        // Wait a bit for the page to fully update
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Check for empty cart message - try multiple selectors
        WebElement emptyCartMessage = null;
        boolean messageFound = false;

        String[] emptyMessageSelectors = {
                "//*[contains(text(),'You have no items in your shopping cart')]",
                "//p[contains(text(),'You have no items in your shopping cart')]",
                ".cart-empty",
                "//*[contains(@class, 'cart-empty')]",
                "//h1[contains(text(),'SHOPPING CART IS EMPTY')]"
        };

        for (String selector : emptyMessageSelectors) {
            try {
                if (selector.startsWith("//") || selector.startsWith("//*")) {
                    emptyCartMessage = driver.findElement(By.xpath(selector));
                } else {
                    emptyCartMessage = driver.findElement(By.cssSelector(selector));
                }

                if (emptyCartMessage.isDisplayed()) {
                    messageFound = true;
                    System.out.println("✓ Empty cart message found with selector: " + selector);
                    System.out.println("✓ Message text: '" + emptyCartMessage.getText() + "'");
                    break;
                }
            } catch (Exception e) {
                // Try next selector
            }
        }

        Assert.assertTrue(
                messageFound,
                "Empty cart message is not displayed!"
        );

        // Verify the shopping cart table is not present or empty
        List<WebElement> remainingItems = driver.findElements(
                By.cssSelector("table#shopping-cart-table tbody tr")
        );

        Assert.assertEquals(
                remainingItems.size(),
                0,
                "Shopping cart still has items!"
        );

        System.out.println("✓ Shopping cart table has 0 items");
        System.out.println("✓ Test 8 passed successfully!");

        // ---------- CLOSE BROWSER ----------
        System.out.println("\nClosing browser...");
        driver.quit();
        System.out.println("✓ Browser closed");
    }
}