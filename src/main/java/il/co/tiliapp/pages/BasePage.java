package il.co.tiliapp.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Shared page actions: waiting, clicking, typing and reading text. */
public abstract class BasePage {
    protected static final By DIALOG = By.cssSelector("[role='dialog']");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected static By button(String text) {
        return By.xpath("//button[normalize-space(.)='" + text + "']");
    }

    protected static By dialogButton(String text) {
        return By.xpath("//*[@role='dialog']//button[normalize-space(.)='" + text + "']");
    }

    /** Locates a field by its visible label. */
    protected static By fieldByLabel(String container, String label) {
        return By.xpath(container + "//*[@id=" + container + "//label[starts-with(normalize-space(.), '" + label + "')]/@for]");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Scrolls to the element and clicks it, retrying while it is covered. */
    protected void click(By locator) {
        wait.ignoring(ElementClickInterceptedException.class)
            .ignoring(StaleElementReferenceException.class)
            .until(d -> {
                // Scroll first: some sections render only when they enter the viewport
                for (WebElement element : d.findElements(locator)) {
                    js("arguments[0].scrollIntoView({block: 'center', behavior: 'instant'})", element);
                    if (element.isDisplayed() && element.isEnabled()) {
                        element.click();
                        return true;
                    }
                }
                return false;
            });
    }

    /** Clears the field with key presses, as a user would, then types. */
    protected void type(By locator, String text) {
        wait.ignoring(ElementNotInteractableException.class).until(d -> {
            WebElement field = visible(locator);
            int length = field.getAttribute("value").length();
            field.sendKeys(Keys.END + Keys.BACK_SPACE.toString().repeat(length) + text);
            return true;
        });
    }

    protected boolean exists(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected List<String> texts(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).toList();
    }

    protected Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    /** Waits for a condition and returns false instead of throwing on timeout. */
    protected boolean happens(ExpectedCondition<?> condition, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(condition);
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public String getPageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public boolean waitForText(String text) {
        return happens(d -> getPageText().contains(text), 10);
    }

    public String getDialogText() {
        return visible(DIALOG).getText();
    }

    public boolean isDialogOpen() {
        return exists(DIALOG);
    }
}
