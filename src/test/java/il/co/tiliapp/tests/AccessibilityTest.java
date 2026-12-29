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

/** Requirement R9: accessibility. */
public class AccessibilityTest extends BaseTest {

    @Test(groups = KNOWN_BUGS, description = "TC-043, BUG-007: skip link moves focus to the content")
    public void skipLinkMovesFocus() {
        new SearchPage(driver).open(baseUrl);
        new Actions(driver).sendKeys(Keys.TAB).perform();
        assertEquals(focused("innerText"), "דלגו לתוכן");
        new Actions(driver).sendKeys(Keys.ENTER).perform();
        assertEquals(focused("id"), "תוכן");
    }

    @Test(groups = KNOWN_BUGS, description = "TC-043, BUG-008: focus returns to the trigger after closing a dialog")
    public void focusReturnsAfterClosing() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFirstPlaceWithKeyboard();
        closeWithEscape(page);
        assertEquals(focused("innerText").trim(), "פרטים על העסק");
    }

    @Test(groups = REGRESSION, description = "TC-043: open and close a dialog with the keyboard")
    public void dialogWorksWithKeyboard() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFirstPlaceWithKeyboard();
        closeWithEscape(page);
        assertFalse(page.isDialogOpen());
    }

    @Test(groups = REGRESSION, description = "TC-044: accessibility settings persist and reset")
    public void accessibilitySettings() {
        HomePage home = new HomePage(driver).open(baseUrl);
        String original = rootStyle();
        home.openAccessibilityMenu();
        home.turnOn("הגדלת טקסט");
        home.turnOn("ניגודיות גבוהה");
        assertTrue(home.isOn("הגדלת טקסט") && home.isOn("ניגודיות גבוהה"));
        String changed = rootStyle();
        assertFalse(changed.equals(original), "settings should change the page");

        driver.navigate().refresh();
        home.openAccessibilityMenu();
        assertEquals(rootStyle(), changed, "settings should survive a refresh");

        home.resetAccessibility();
        assertFalse(home.isOn("הגדלת טקסט") || home.isOn("ניגודיות גבוהה"));
        assertEquals(rootStyle(), original);
    }

    @Test(groups = REGRESSION, description = "TC-045: every control on the search page has an accessible name")
    public void controlsHaveNames() {
        new SearchPage(driver).open(baseUrl);
        List<Rule> problems = new AxeBuilder()
            .withOnlyRules(List.of("button-name", "link-name", "label", "select-name")).analyze(driver).getViolations();
        assertTrue(problems.isEmpty(), describe(problems));
    }

    @Test(groups = KNOWN_BUGS, description = "TC-045, BUG-013: dialog close button has a Hebrew name")
    public void closeButtonHasHebrewName() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFirstPlace();
        Object english = ((JavascriptExecutor) driver).executeScript(
            "return [...document.querySelectorAll('[role=dialog] button')].filter(b => !/[א-ת]/.test(b.getAttribute('aria-label') || b.textContent)).length");
        assertEquals(((Number) english).intValue(), 0, "dialog buttons without a Hebrew name");
    }

    @Test(groups = KNOWN_BUGS, description = "TC-059, BUG-009: text contrast")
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
        rules.forEach(r -> text.append(r.getId()).append(": ").append(r.getNodes().size()).append(" elements "));
        return text.toString();
    }
}
