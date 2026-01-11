package tests;

import base.BaseTest;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Test6_SortingWishlist extends BaseTest {

    @Test
    public void verifySortingAndWishlist() {

        Actions actions = new Actions(driver);
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // ---------- LOGIN ----------
        HomePage homePage = new HomePage(driver);
        LoginPage loginPage = new LoginPage(driver);

        homePage.openLoginPage();
        loginPage.login("erdi@test.com", "Test@12345");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".welcome-msg")
        ));

        // ---------- Navigate to Women → View All Women ----------
        navigateToAllWomen(actions);

        // ---------- Sort by Price ----------
        sortByPrice();

        // ---------- Capture product prices ----------
        List<WebElement> productElements = wait.until(
                ExpectedConditions.numberOfElementsToBeMoreThan(
                        By.cssSelector("ul.products-grid li.item"),
                        1
                )
        );

        List<Double> pricesUI = new ArrayList<>();
        for (WebElement product : productElements) {
            Double price;
            List<WebElement> specialPrice = product.findElements(
                    By.cssSelector(".price-box .special-price .price")
            );

            if (!specialPrice.isEmpty()) {
                price = parsePrice(specialPrice.get(0).getText());
            } else {
                WebElement regularPrice = product.findElement(
                        By.cssSelector(".price-box .regular-price .price")
                );
                price = parsePrice(regularPrice.getText());
            }

            pricesUI.add(price);
        }

        // ---------- Verify prices sorted ASC ----------
        List<Double> sortedPrices = new ArrayList<>(pricesUI);
        Collections.sort(sortedPrices);
        Assert.assertEquals(pricesUI, sortedPrices,
                "Products are NOT sorted by price in ascending order");

        // ---------- Add first product to Wishlist ----------
        addProductToWishlist(0, actions, js);

        // ---------- Go back and add second product ----------
        driver.navigate().back();
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("ul.products-grid li.item"),
                1
        ));

        addProductToWishlist(1, actions, js);

        // ---------- Verify Wishlist count ----------
        WebElement accountMenu = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a.skip-account"))
        );
        accountMenu.click();

// Wait until the wishlist link inside account menu is visible
        WebElement wishlistCount = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[@id='header-account']//a[contains(text(),'My Wishlist')]"))
        );

// Assert it contains "2 items"
        Assert.assertTrue(
                wishlistCount.getText().contains("(2 items)"),
                "Wishlist count is NOT 2 items"
        );

    }

    // ---------- Helper: parse price ----------
    private Double parsePrice(String priceText) {
        priceText = priceText.replace("$", "").replace(",", "").trim();
        return Double.parseDouble(priceText);
    }

    // ---------- Helper: navigate to View All Women ----------
    private void navigateToAllWomen(Actions actions) {
        WebElement womenMenu = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[text()='Women']"))
        );
        actions.moveToElement(womenMenu).perform();

        WebElement viewAllWomen = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='View All Women']"))
        );
        viewAllWomen.click();
    }

    // ---------- Helper: sort by price ----------
    private void sortByPrice() {
        WebElement sortDropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.sort-by select"))
        );
        Select sortBy = new Select(sortDropdown);
        sortBy.selectByVisibleText("Price");

        // Wait until page refresh (URL contains order=price)
        wait.until(ExpectedConditions.urlContains("order=price"));
    }

    // ---------- Helper: add product to wishlist ----------
    private void addProductToWishlist(int productIndex, Actions actions, JavascriptExecutor js) {
        List<WebElement> products = driver.findElements(By.cssSelector("ul.products-grid li.item"));
        WebElement product = products.get(productIndex);

        actions.moveToElement(product).perform();
        WebElement wishlistBtn = product.findElement(By.cssSelector("a.link-wishlist"));

        js.executeScript("arguments[0].scrollIntoView(true);", wishlistBtn);
        js.executeScript("arguments[0].click();", wishlistBtn);

        // Handle alert if present
        try {
            Alert alert = driver.switchTo().alert();
            alert.accept();
        } catch (NoAlertPresentException ignored) {}

        // Wait for redirect to wishlist page
        wait.until(ExpectedConditions.urlContains("wishlist"));
    }
}
