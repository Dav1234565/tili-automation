package il.co.tiliapp.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Saved places page. */
public class SavedPage extends BasePage {
    private final By removeButtons = By.cssSelector("button[aria-label^='הסרת']");

    public SavedPage(WebDriver driver) {
        super(driver);
    }

    public SavedPage open(String baseUrl) {
        driver.get(baseUrl + "/saved");
        visible(By.tagName("h1"));
        return this;
    }

    public boolean hasPlace(String name) {
        return happens(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(@aria-label, \"" + name + "\")]")), 10);
    }

    public void removeFirst() {
        click(removeButtons);
        wait.until(ExpectedConditions.numberOfElementsToBe(removeButtons, 0));
    }

    public void undo() {
        click(button("ביטול"));
    }

    /** Whether the accessibility button overlaps the title. */
    public boolean isTitleCovered() {
        return Boolean.TRUE.equals(js(
            "const a = document.querySelector('h1').getBoundingClientRect();"
            + "const b = document.querySelector(\"[aria-label^='אפשרויות נגישות']\").getBoundingClientRect();"
            + "return a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom"));
    }
}
