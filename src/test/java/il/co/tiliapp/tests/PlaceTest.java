package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.SavedPage;
import il.co.tiliapp.pages.SearchPage;
import org.openqa.selenium.WindowType;
import org.testng.annotations.Test;

/** דרישות R2, R3 ו-R5: פרטי מקום, קופונים ושמורים. */
public class PlaceTest extends BaseTest {

    @Test(groups = REGRESSION, description = "TC-014: פתיחת פרטי מקום")
    public void placeDetails() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        String name = page.openFirstPlace();
        String details = page.getDialogText();
        for (String expected : new String[] {name, "כשרות", "שבת", "נגישות", "הטבה בלעדית"}) {
            assertTrue(details.contains(expected), "חסר בחלון: " + expected);
        }
    }

    @Test(groups = KNOWN_BUGS, description = "TC-015, BUG-010: הדירוג נשמר אחרי רענון")
    public void ratingIsSaved() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.rateFirstPlace(2);
        String chosen = page.getFirstPlaceRating();
        assertTrue(chosen.contains("2 מתוך 5"), chosen);

        driver.navigate().refresh();
        page.waitForPlaces();
        assertEquals(page.getFirstPlaceRating(), chosen, "הדירוג אמור להישמר");
    }

    @Test(groups = REGRESSION, description = "TC-016: קופון חינם בלי התחברות")
    public void couponRequiresLogin() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFreeCoupon();
        assertTrue(page.getDialogText().contains("הקופון מחכה לכם"), page.getDialogText());
        assertTrue(page.getDialogText().contains("המשך עם Google"));
    }

    @Test(groups = REGRESSION, description = "TC-024: שמירת מקום")
    public void savePlace() {
        String name = saveFirstPlace();
        assertTrue(new SavedPage(driver).open(baseUrl).hasPlace(name), "המקום אמור להופיע בשמורים");
    }

    @Test(groups = REGRESSION, description = "TC-025: הסרה וביטול")
    public void removeAndUndo() {
        String name = saveFirstPlace();
        SavedPage saved = new SavedPage(driver).open(baseUrl);
        saved.removeFirst();
        assertTrue(saved.waitForText("הוסר מהשמורים"));
        saved.undo();
        assertTrue(saved.hasPlace(name), "אחרי ביטול המקום אמור לחזור");
    }

    @Test(groups = REGRESSION, description = "TC-026: שמורים אחרי סגירת הלשונית")
    public void savedPlaceSurvivesClosingTab() {
        String name = saveFirstPlace();
        String oldTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        String newTab = driver.getWindowHandle();
        driver.switchTo().window(oldTab).close();
        driver.switchTo().window(newTab);
        assertTrue(new SavedPage(driver).open(baseUrl).hasPlace(name));
    }

    @Test(groups = KNOWN_BUGS, description = "TC-060, BUG-015: ההנחיה במסך שמורים ריק תואמת לכרטיס")
    public void emptySavedInstructionIsPossible() {
        SavedPage saved = new SavedPage(driver).open(baseUrl);
        assertTrue(saved.waitForText("סמל הסימנייה"), "ההנחיה השתנתה, יש לעדכן את הבדיקה");
        assertTrue(new SearchPage(driver).open(baseUrl).firstPlaceHasBookmarkButton(), "בכרטיס אין סמל סימנייה");
    }

    private String saveFirstPlace() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        String name = page.openFirstPlace();
        assertFalse(name.isEmpty());
        page.saveOpenPlace();
        return name;
    }
}
