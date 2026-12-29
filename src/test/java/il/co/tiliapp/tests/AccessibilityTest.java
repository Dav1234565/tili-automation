package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import il.co.tiliapp.pages.HomePage;
import il.co.tiliapp.pages.SearchPage;
import java.util.List;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.interactions.Actions;
import org.testng.annotations.Test;

/** דרישה R9: נגישות. */
public class AccessibilityTest extends BaseTest {

    @Test(groups = KNOWN_BUGS, description = "TC-043, BUG-007: \"דלגו לתוכן\" מעביר את הפוקוס")
    public void skipLinkMovesFocus() {
        new SearchPage(driver).open(baseUrl);
        new Actions(driver).sendKeys(Keys.TAB).perform();
        assertEquals(focused("innerText"), "דלגו לתוכן");
        new Actions(driver).sendKeys(Keys.ENTER).perform();
        assertEquals(focused("id"), "תוכן");
    }

    @Test(groups = KNOWN_BUGS, description = "TC-043, BUG-008: הפוקוס חוזר לכפתור אחרי סגירת חלון")
    public void focusReturnsAfterClosing() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFirstPlaceWithKeyboard();
        closeWithEscape(page);
        assertEquals(focused("innerText").trim(), "פרטים על העסק");
    }

    @Test(groups = REGRESSION, description = "TC-043: פתיחה וסגירה של חלון במקלדת")
    public void dialogWorksWithKeyboard() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFirstPlaceWithKeyboard();
        closeWithEscape(page);
        assertFalse(page.isDialogOpen());
    }

    @Test(groups = REGRESSION, description = "TC-044: התאמות נגישות נשמרות ומתאפסות")
    public void accessibilitySettings() {
        HomePage home = new HomePage(driver).open(baseUrl);
        String original = rootStyle();
        home.openAccessibilityMenu();
        home.turnOn("הגדלת טקסט");
        home.turnOn("ניגודיות גבוהה");
        assertTrue(home.isOn("הגדלת טקסט") && home.isOn("ניגודיות גבוהה"));
        String changed = rootStyle();
        assertFalse(changed.equals(original), "ההתאמות אמורות לשנות את העמוד");

        driver.navigate().refresh();
        home.openAccessibilityMenu();
        assertEquals(rootStyle(), changed, "ההתאמות אמורות להישמר אחרי רענון");

        home.resetAccessibility();
        assertFalse(home.isOn("הגדלת טקסט") || home.isOn("ניגודיות גבוהה"));
        assertEquals(rootStyle(), original);
    }

    @Test(groups = REGRESSION, description = "TC-045: לכל כפתור ושדה בעמוד החיפוש יש שם")
    public void controlsHaveNames() {
        new SearchPage(driver).open(baseUrl);
        List<Rule> problems = new AxeBuilder()
            .withOnlyRules(List.of("button-name", "link-name", "label", "select-name")).analyze(driver).getViolations();
        assertTrue(problems.isEmpty(), describe(problems));
    }

    @Test(groups = KNOWN_BUGS, description = "TC-045, BUG-013: שם כפתור הסגירה בעברית")
    public void closeButtonHasHebrewName() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFirstPlace();
        Object english = ((JavascriptExecutor) driver).executeScript(
            "return [...document.querySelectorAll('[role=dialog] button')].filter(b => !/[א-ת]/.test(b.getAttribute('aria-label') || b.textContent)).length");
        assertEquals(((Number) english).intValue(), 0, "יש בחלון כפתור בלי שם בעברית");
    }

    @Test(groups = KNOWN_BUGS, description = "TC-059, BUG-009: ניגודיות טקסט")
    public void textContrast() {
        new SearchPage(driver).open(baseUrl);
        List<Rule> problems = new AxeBuilder().withOnlyRules(List.of("color-contrast")).analyze(driver).getViolations();
        assertTrue(problems.isEmpty(), describe(problems));
    }

    private void closeWithEscape(SearchPage page) {
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(5)).until(d -> !page.isDialogOpen());
    }

    private String focused(String property) {
        return String.valueOf(((JavascriptExecutor) driver).executeScript("return document.activeElement[arguments[0]]", property));
    }

    private String rootStyle() {
        return (String) ((JavascriptExecutor) driver).executeScript(
            "const e = document.documentElement; return getComputedStyle(e).fontSize + e.className + JSON.stringify(e.dataset)");
    }

    private static String describe(List<Rule> rules) {
        StringBuilder text = new StringBuilder();
        rules.forEach(r -> text.append(r.getId()).append(": ").append(r.getNodes().size()).append(" רכיבים "));
        return text.toString();
    }
}
