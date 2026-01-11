package tests;

import base.BaseTest;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class Test7_ShoppingCart extends BaseTest {

    @Test
    public void verifyShoppingCart() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // ---------- LOGIN ----------
        driver.get("https://ecommerce.tealiumdemo.com/customer/account/login/");

        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
        emailInput.sendKeys("erdi@test.com");

        WebElement passwordInput = driver.findElement(By.id("pass"));
        passwordInput.sendKeys("Test@12345");

        WebElement loginBtn = driver.findElement(By.id("send2"));
        loginBtn.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".welcome-msg")));

        // ---------- Go to My Wishlist ----------
        WebElement accountMenu = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a.skip-account"))
        );
        accountMenu.click();

        WebElement wishlistLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='header-account']//a[contains(text(),'My Wishlist')]"))
        );
        wishlistLink.click();

        // Wait for wishlist page to load
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("wishlist-table")));

        // ---------- Add FIRST product to Cart ----------
        System.out.println("Adding first product...");
        addProductToCartFromWishlist(1, js, wait);

        // ---------- Go back to My Wishlist ----------
        driver.navigate().to("https://ecommerce.tealiumdemo.com/wishlist/");

        // Handle any alert that might appear
        try {
            Thread.sleep(1000); // Give time for alert to appear
            Alert alert = driver.switchTo().alert();
            System.out.println("Alert detected: " + alert.getText());
            alert.accept(); // Click OK
            System.out.println("✓ Alert accepted");
        } catch (Exception e) {
            // No alert, continue
            System.out.println("No alert detected");
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("wishlist-table")));

        // ---------- Add SECOND product to Cart ----------
        // After adding first product, it's removed from wishlist, so second product is now at position 1
        System.out.println("Adding second product...");
        addProductToCartFromWishlist(1, js, wait); // Changed from 2 to 1!

        // ---------- Change quantity of first item to 2 ----------
        System.out.println("Navigating to shopping cart...");
        driver.navigate().to("https://ecommerce.tealiumdemo.com/checkout/cart/");

        // Handle any alert that might appear
        try {
            Thread.sleep(1000);
            Alert alert = driver.switchTo().alert();
            System.out.println("Alert detected: " + alert.getText());
            alert.accept();
            System.out.println("✓ Alert accepted");
        } catch (Exception e) {
            // No alert
        }

        // Wait for cart page to load completely
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("shopping-cart-table")));
        System.out.println("✓ Shopping cart page loaded");

        // Wait a bit for page to fully load and any dynamic updates to finish
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Changing quantity to 2...");

        // Selector for the first quantity input
        By qtyInputSelector = By.cssSelector("table#shopping-cart-table tbody tr:first-child input.input-text.qty");

        boolean success = false;
        int maxAttempts = 5;

        // Try multiple times in case of stale element
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                System.out.println("Attempt " + attempt + " of " + maxAttempts);

                // Re-find the element fresh each time to avoid stale reference
                WebElement qtyInput = wait.until(ExpectedConditions.presenceOfElementLocated(qtyInputSelector));

                // Scroll to element
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", qtyInput);
                Thread.sleep(500);

                // Print current value
                String currentValue = qtyInput.getAttribute("value");
                System.out.println("  Current quantity value: " + currentValue);

                // Use Actions to interact with the element
                Actions actions = new Actions(driver);

                // Try clicking and typing
                actions.moveToElement(qtyInput)
                        .click()
                        .pause(Duration.ofMillis(300))
                        .keyDown(Keys.COMMAND) // Use COMMAND for Mac, CONTROL for Windows
                        .sendKeys("a")
                        .keyUp(Keys.COMMAND)
                        .pause(Duration.ofMillis(200))
                        .sendKeys("2")
                        .build()
                        .perform();

                System.out.println("  ✓ Sent keys to input field");
                Thread.sleep(500);

                // Re-find element to check the value (fresh reference)
                qtyInput = driver.findElement(qtyInputSelector);
                String newValue = qtyInput.getAttribute("value");
                System.out.println("  New quantity value: " + newValue);

                if ("2".equals(newValue)) {
                    System.out.println("✓ Successfully changed quantity to 2!");
                    success = true;
                    break;
                } else {
                    System.out.println("  ⚠ Value not changed, trying again...");
                }

            } catch (StaleElementReferenceException e) {
                System.out.println("  ⚠ Stale element on attempt " + attempt + ", retrying...");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    ie.printStackTrace();
                }
            } catch (Exception e) {
                System.out.println("  ✗ Attempt " + attempt + " failed: " + e.getMessage());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    ie.printStackTrace();
                }
            }
        }

        if (!success) {
            throw new RuntimeException("Failed to change quantity to 2 after " + maxAttempts + " attempts!");
        }

        // Wait a bit for any JavaScript validation
        try {
            Thread.sleep(800);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Now click the UPDATE button
        By updateButtonSelector = By.cssSelector("table#shopping-cart-table tbody tr:first-child button.btn-update");
        WebElement updateButton = wait.until(ExpectedConditions.elementToBeClickable(updateButtonSelector));

        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", updateButton);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Get a reference to the input before clicking update (for staleness check)
        WebElement qtyInputForStalenessCheck = driver.findElement(qtyInputSelector);

        // Click the update button
        System.out.println("Clicking Update button...");
        js.executeScript("arguments[0].click();", updateButton);
        System.out.println("✓ Clicked Update button");

        // Wait for the page to reload/update - look for stale element (page refresh)
        try {
            wait.until(ExpectedConditions.stalenessOf(qtyInputForStalenessCheck));
            System.out.println("✓ Page updated");
        } catch (Exception e) {
            System.out.println("⚠ No page refresh detected, waiting fixed time...");
        }

        // Additional wait for cart to recalculate
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Verify the quantity changed
        WebElement updatedQtyInput = driver.findElement(qtyInputSelector);
        String newQty = updatedQtyInput.getAttribute("value");
        System.out.println("Updated quantity value: " + newQty);
        Assert.assertEquals(newQty, "2", "Quantity was not updated to 2");

        // ---------- Verify Grand Total ----------
        System.out.println("Verifying Grand Total calculation...");

        // Wait for the totals section to be visible
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".cart-totals")));

        // Get all product subtotals (price * quantity for each item)
        List<WebElement> productTotals = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.cssSelector("table#shopping-cart-table tbody tr td.product-cart-total span.price")
        ));

        System.out.println("Found " + productTotals.size() + " product total(s)");

        double sum = 0;
        for (WebElement priceElement : productTotals) {
            String priceText = priceElement.getText();
            double price = parsePrice(priceText);
            System.out.println("  Product total: " + priceText + " = $" + price);
            sum += price;
        }

        // Try multiple selectors for Grand Total since the structure might vary
        WebElement grandTotalElement = null;
        double grandTotal = 0;

        try {
            // Try selector 1: Standard grand total in totals table
            grandTotalElement = driver.findElement(By.cssSelector(".cart-totals .grand-totals .price, .totals .grand-total .price"));
            grandTotal = parsePrice(grandTotalElement.getText());
        } catch (Exception e1) {
            try {
                // Try selector 2: Alternative structure
                grandTotalElement = driver.findElement(By.cssSelector(".grand-total strong .price"));
                grandTotal = parsePrice(grandTotalElement.getText());
            } catch (Exception e2) {
                try {
                    // Try selector 3: Look for any element with "Grand Total" text nearby
                    List<WebElement> allPrices = driver.findElements(By.cssSelector(".cart-totals .price, .totals .price"));
                    // Get the last price element which is usually the grand total
                    if (!allPrices.isEmpty()) {
                        grandTotalElement = allPrices.get(allPrices.size() - 1);
                        grandTotal = parsePrice(grandTotalElement.getText());
                    }
                } catch (Exception e3) {
                    System.out.println("✗ Could not find Grand Total element");
                    System.out.println("Page HTML around totals:");
                    WebElement totalsSection = driver.findElement(By.cssSelector(".cart-totals, .totals"));
                    System.out.println(totalsSection.getAttribute("outerHTML"));
                    throw new RuntimeException("Unable to locate Grand Total element with any selector");
                }
            }
        }

        System.out.println("Sum of all items: $" + String.format("%.2f", sum));
        System.out.println("Grand Total: $" + String.format("%.2f", grandTotal));

        Assert.assertEquals(sum, grandTotal, 0.01, "Sum of all item totals does NOT match Grand Total");
        System.out.println("✓ Test passed! Grand Total matches sum of items.");
    }

    // ---------- Helper: Add product to cart from wishlist ----------
    private void addProductToCartFromWishlist(int productIndex, JavascriptExecutor js, WebDriverWait wait) {
        // Get the specific product row on wishlist page
        String rowSelector = "table#wishlist-table tbody tr:nth-child(" + productIndex + ")";
        WebElement productRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(rowSelector)));

        // Scroll to product
        js.executeScript("arguments[0].scrollIntoView(true);", productRow);

        // Get initial cart count
        int initialCount = getCartCount();
        System.out.println("Initial cart count: " + initialCount);

        // Click "Add to Cart" button on wishlist page - this will redirect to product page
        WebElement addToCartBtnWishlist = productRow.findElement(By.cssSelector("button.btn-cart"));
        js.executeScript("arguments[0].scrollIntoView(true);", addToCartBtnWishlist);
        addToCartBtnWishlist.click();

        // ---------- NOW WE ARE ON THE PRODUCT PAGE ----------
        // Wait for the product page to load (color/size options appear)
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("product-options-wrapper")));
        System.out.println("✓ Redirected to product page");

        // ---------- SELECT COLOR ----------
        List<WebElement> colorSwatches = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.cssSelector("ul#configurable_swatch_color li a")
        ));

        if (!colorSwatches.isEmpty()) {
            System.out.println("Found " + colorSwatches.size() + " color options");
            WebElement firstColor = colorSwatches.get(0);

            // Scroll to color swatch
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", firstColor);

            // Click with JS
            js.executeScript("arguments[0].click();", firstColor);
            System.out.println("✓ Clicked color option");

            // Wait for JavaScript to process
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // ---------- SELECT SIZE ----------
        List<WebElement> sizeSwatches = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.cssSelector("ul#configurable_swatch_size li a")
        ));

        if (!sizeSwatches.isEmpty()) {
            System.out.println("Found " + sizeSwatches.size() + " size options");

            // Find first available size
            for (WebElement sizeOption : sizeSwatches) {
                String className = sizeOption.getAttribute("class");
                if (!className.contains("not-available")) {
                    // Scroll to size swatch
                    js.executeScript("arguments[0].scrollIntoView({block: 'center'});", sizeOption);

                    // Click with JS
                    js.executeScript("arguments[0].click();", sizeOption);
                    System.out.println("✓ Clicked size option: " + sizeOption.getText());

                    // Wait for JavaScript to process
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
        }

        // ---------- CLICK ADD TO CART ON PRODUCT PAGE ----------
        // Wait longer for form to be ready after size/color selection
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Check if there are any error messages before clicking
        try {
            List<WebElement> errorMsgs = driver.findElements(By.cssSelector(".error-msg, .validation-advice"));
            if (!errorMsgs.isEmpty()) {
                System.out.println("⚠ Warning: Error messages found on page:");
                for (WebElement error : errorMsgs) {
                    if (error.isDisplayed()) {
                        System.out.println("  - " + error.getText());
                    }
                }
            }
        } catch (Exception e) {
            // Ignore
        }

        // Find the form and submit it via JavaScript (more reliable than clicking button)
        try {
            // Method 1: Submit the form directly via JavaScript
            js.executeScript("if (typeof productAddToCartForm !== 'undefined') { productAddToCartForm.submit(); }");
            System.out.println("✓ Submitted form via JavaScript");
        } catch (Exception e) {
            System.out.println("⚠ Could not submit via productAddToCartForm, trying button click...");

            // Method 2: Click the button if form submit didn't work
            WebElement addToCartBtnProduct = driver.findElement(By.cssSelector("button.btn-cart"));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", addToCartBtnProduct);

            try {
                Thread.sleep(500);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }

            js.executeScript("arguments[0].click();", addToCartBtnProduct);
            System.out.println("✓ Clicked Add to Cart button");
        }

        // ---------- WAIT FOR CART COUNT TO INCREASE OR SUCCESS MESSAGE ----------
        boolean added = false;

        // Wait up to 15 seconds for the product to be added
        for (int i = 0; i < 30; i++) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Check for success message
            try {
                WebElement successMsg = driver.findElement(By.cssSelector(".success-msg"));
                if (successMsg.isDisplayed()) {
                    System.out.println("✓ Success message appeared!");
                    added = true;
                    break;
                }
            } catch (Exception e) {
                // No success message yet
            }

            // Also check cart count
            int currentCount = getCartCount();
            if (currentCount > initialCount) {
                System.out.println("✓ Product added to cart! Cart count: " + currentCount);
                added = true;
                break;
            }

            // Debug: print current status every 5 attempts
            if (i % 5 == 0 && i > 0) {
                System.out.println("  Waiting... (attempt " + i + "/30, cart count: " + currentCount + ")");
            }
        }

        if (!added) {
            System.out.println("✗ Failed to add product to cart!");

            // Take a screenshot of the current page for debugging
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // Check if there are any error messages
            try {
                List<WebElement> errorMsgs = driver.findElements(By.cssSelector(".error-msg, .validation-advice, .messages li"));
                for (WebElement error : errorMsgs) {
                    if (error.isDisplayed()) {
                        System.out.println("Error on page: " + error.getText());
                    }
                }
            } catch (Exception e) {
                // Ignore
            }

            throw new RuntimeException("Product was not added to cart - cart count did not increase");
        }
    }

    // ---------- Helper: Get current cart count ----------
    private int getCartCount() {
        try {
            WebElement cartCountEl = driver.findElement(By.cssSelector("a.skip-cart .count"));
            String countText = cartCountEl.getText().replaceAll("[^0-9]", "");
            return countText.isEmpty() ? 0 : Integer.parseInt(countText);
        } catch (Exception e) {
            return 0;
        }
    }

    // ---------- Helper: parse price ----------
    private double parsePrice(String priceText) {
        priceText = priceText.replace("$", "").replace(",", "").trim();
        return Double.parseDouble(priceText);
    }
}