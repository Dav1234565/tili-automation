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

/** פעולות משותפות לכל העמודים: המתנה, לחיצה, הקלדה וקריאת טקסט. */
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

    /** שדה לפי הכיתוב שלו, כמו שהמשתמש רואה אותו. */
    protected static By fieldByLabel(String container, String label) {
        return By.xpath(container + "//*[@id=" + container + "//label[starts-with(normalize-space(.), '" + label + "')]/@for]");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** גולל לרכיב ולוחץ. מנסה שוב אם משהו מסתיר אותו לרגע. */
    protected void click(By locator) {
        wait.ignoring(ElementClickInterceptedException.class)
            .ignoring(StaleElementReferenceException.class)
            .until(d -> {
                // קודם גוללים: חלק מהאזורים בעמוד מצוירים רק כשמגיעים אליהם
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

    /** מוחק את התוכן הקיים כמו משתמש, תו אחרי תו, ואז מקליד. */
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

    /** מחכה לתנאי, ומחזיר false במקום להיכשל אם הוא לא התקיים. */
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
