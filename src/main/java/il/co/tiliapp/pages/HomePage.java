package il.co.tiliapp.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Home page, menus and the floating tools shown on every page. */
public class HomePage extends BasePage {
    private final By tuliButton = By.cssSelector("[aria-label^='טולי, העוזרת']");
    private final By accessibilityButton = By.cssSelector("[aria-label^='אפשרויות נגישות']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String baseUrl) {
        driver.get(baseUrl + "/");
        visible(By.tagName("h1"));
        waitForPlaces();
        return this;
    }

    /** Late content shifts the sections, so wait for the place cards. */
    public void waitForPlaces() {
        wait.until(d -> d.getCurrentUrl().endsWith("/") && exists(By.cssSelector("[role='list'] > [data-index]")));
    }

    public ContactDialog openContact() {
        click(By.xpath("//footer//button[normalize-space(.)='צור קשר']"));
        visible(DIALOG);
        return new ContactDialog(driver);
    }

    public BusinessDialog openBusinessForm() {
        click(By.xpath("(//button[normalize-space(.)='פרסם את העסק שלך'])[1]"));
        visible(DIALOG);
        return new BusinessDialog(driver);
    }

    public void openTuli() {
        click(tuliButton);
    }

    public void openAccessibilityMenu() {
        click(accessibilityButton);
        visible(By.cssSelector("[role='switch']"));
    }

    public void turnOn(String option) {
        click(By.xpath("//button[@role='switch'][contains(., '" + option + "')]"));
    }

    public boolean isOn(String option) {
        return "true".equals(visible(By.xpath("//button[@role='switch'][contains(., '" + option + "')]")).getAttribute("aria-checked"));
    }

    public void resetAccessibility() {
        click(button("איפוס התאמות"));
    }

    public void clickTopMenu(String item) {
        click(By.xpath("//nav[@aria-label='Main']//a[normalize-space(.)='" + item + "']"));
    }

    public void clickBottomMenu(String item) {
        click(By.xpath("//nav[@aria-label='תפריט תחתון']//*[self::a or self::button][normalize-space(.)='" + item + "']"));
    }

    /** Whether the section sits near the top of the viewport once scrolling stops. */
    public boolean isSectionInView(String sectionId) {
        return happens(d -> Boolean.TRUE.equals(js(
            "const e = document.getElementById(arguments[0]); if (!e) return false;"
            + "const r = e.getBoundingClientRect(); return r.top < innerHeight / 2 && r.bottom > innerHeight / 4", sectionId)), 6)
            && stays(sectionId);
    }

    /** Whether the browser loaded the web font rather than a fallback. */
    public boolean isFontLoaded(String family) {
        return happens(d -> Boolean.TRUE.equals(js(
            "return [...document.fonts].some(f => f.family.includes(arguments[0]) && f.status === 'loaded')", family)), 10);
    }

    private boolean stays(String sectionId) {
        // Smooth scrolling: verify the page stopped at the section, not just passed it
        long[] last = {-1, 0};
        wait.until(d -> {
            long y = ((Number) js("return Math.round(scrollY)")).longValue();
            last[1] = y == last[0] ? last[1] + 1 : 0;
            last[0] = y;
            return last[1] >= 3;
        });
        return Boolean.TRUE.equals(js(
            "const r = document.getElementById(arguments[0]).getBoundingClientRect();"
            + "return r.top < innerHeight / 2 && r.bottom > innerHeight / 4", sectionId));
    }
}
