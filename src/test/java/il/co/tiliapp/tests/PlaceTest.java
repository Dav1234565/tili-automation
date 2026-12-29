package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.SavedPage;
import il.co.tiliapp.pages.SearchPage;
import org.openqa.selenium.WindowType;
import org.testng.annotations.Test;

/** Requirements R2, R3 and R5: place details, coupons and saved places. */
public class PlaceTest extends BaseTest {

    @Test(groups = REGRESSION, description = "TC-014: open place details")
    public void placeDetails() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        String name = page.openFirstPlace();
        String details = page.getDialogText();
        for (String expected : new String[] {name, "כשרות", "שבת", "נגישות", "הטבה בלעדית"}) {
            assertTrue(details.contains(expected), "missing from the dialog: " + expected);
        }
    }

    @Test(groups = KNOWN_BUGS, description = "TC-015, BUG-010: rating survives a refresh")
    public void ratingIsSaved() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.rateFirstPlace(2);
        String chosen = page.getFirstPlaceRating();
        assertTrue(chosen.contains("2 מתוך 5"), chosen);

        driver.navigate().refresh();
        page.waitForPlaces();
        assertEquals(page.getFirstPlaceRating(), chosen, "the rating should be saved");
    }

    @Test(groups = REGRESSION, description = "TC-016: free coupon requires login")
    public void couponRequiresLogin() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        page.openFreeCoupon();
        assertTrue(page.getDialogText().contains("הקופון מחכה לכם"), page.getDialogText());
        assertTrue(page.getDialogText().contains("המשך עם Google"));
    }

    @Test(groups = REGRESSION, description = "TC-024: save a place")
    public void savePlace() {
        String name = saveFirstPlace();
        assertTrue(new SavedPage(driver).open(baseUrl).hasPlace(name), "the place should appear in saved places");
    }

    @Test(groups = REGRESSION, description = "TC-025: remove and undo")
    public void removeAndUndo() {
        String name = saveFirstPlace();
        SavedPage saved = new SavedPage(driver).open(baseUrl);
        saved.removeFirst();
        assertTrue(saved.waitForText("הוסר מהשמורים"));
        saved.undo();
        assertTrue(saved.hasPlace(name), "the place should return after undo");
    }

    @Test(groups = REGRESSION, description = "TC-026: saved places survive closing the tab")
    public void savedPlaceSurvivesClosingTab() {
        String name = saveFirstPlace();
        String oldTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        String newTab = driver.getWindowHandle();
        driver.switchTo().window(oldTab).close();
        driver.switchTo().window(newTab);
        assertTrue(new SavedPage(driver).open(baseUrl).hasPlace(name));
    }

    @Test(groups = KNOWN_BUGS, description = "TC-060, BUG-015: empty-state instruction matches the card")
    public void emptySavedInstructionIsPossible() {
        SavedPage saved = new SavedPage(driver).open(baseUrl);
        assertTrue(saved.waitForText("סמל הסימנייה"), "the instruction changed, update this test");
        assertTrue(new SearchPage(driver).open(baseUrl).firstPlaceHasBookmarkButton(), "the card has no bookmark icon");
    }

    private String saveFirstPlace() {
        SearchPage page = new SearchPage(driver).open(baseUrl);
        String name = page.openFirstPlace();
        assertFalse(name.isEmpty());
        page.saveOpenPlace();
        return name;
    }
}
