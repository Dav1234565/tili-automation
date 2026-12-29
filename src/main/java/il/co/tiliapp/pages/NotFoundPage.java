package il.co.tiliapp.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

/** Page shown for an unknown URL. */
public class NotFoundPage extends BasePage {
    private final By searchBox = By.id("search-input");

    public NotFoundPage(WebDriver driver) {
        super(driver);
    }

    public NotFoundPage open(String baseUrl) {
        driver.get(baseUrl + "/nope");
        visible(searchBox);
        return this;
    }

    public boolean hasWayHome() {
        return exists(By.xpath("//a[contains(., 'חזרה לדף הבית')] | //button[contains(., 'חזרה לדף הבית')]"));
    }

    public void searchFor(String text) {
        type(searchBox, text);
        driver.findElement(searchBox).sendKeys(Keys.ENTER);
    }
}
