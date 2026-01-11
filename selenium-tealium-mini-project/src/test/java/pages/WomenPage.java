package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WomenPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;

    // Locators
    private By womenMenu = By.xpath("//a[text()='Women']");
    private By viewAllWomen = By.xpath("//a[text()='View All Women']");
    private By firstProduct = By.cssSelector(".products-grid li:first-child");
    private By addToCartButton = By.cssSelector(".products-grid li:first-child button");

    public WomenPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.actions = new Actions(driver);
    }

    public void hoverWomenMenu() {
        WebElement women = wait.until(ExpectedConditions.visibilityOfElementLocated(womenMenu));
        actions.moveToElement(women).perform();
    }

    public void clickViewAllWomen() {
        WebElement viewAll = wait.until(ExpectedConditions.elementToBeClickable(viewAllWomen));
        viewAll.click();
    }

    public void hoverFirstProduct() {
        WebElement product = wait.until(ExpectedConditions.visibilityOfElementLocated(firstProduct));
        actions.moveToElement(product).perform();
    }

    public boolean isAddToCartVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(addToCartButton)).isDisplayed();
    }
}
