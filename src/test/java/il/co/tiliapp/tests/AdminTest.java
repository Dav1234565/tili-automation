package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.AdminPage;
import il.co.tiliapp.pages.SearchPage;
import java.util.List;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/** Requirement R7: admin page. Runs against the local demo only, never against production. */
public class AdminTest extends BaseTest {
    private static final String BUSINESS = "עסק בדיקה";
    private AdminPage admin;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void openAdmin() {
        logInDemo();
        admin = new AdminPage(driver).open(baseUrl);
    }

    @Test(groups = DEMO, description = "TC-034: add a business")
    public void addBusiness() {
        admin.addBusiness(BUSINESS, "אשדוד");
        SearchPage search = searchFor(BUSINESS);
        assertEquals(search.getPlaceNames(), List.of(BUSINESS));
        assertTrue(search.getPlaceTexts().get(0).contains("אשדוד"));
    }

    @Test(groups = DEMO, description = "TC-035: name and city are required")
    public void nameAndCityAreRequired() {
        admin.startNewBusiness();
        admin.fill("", "אשדוד");
        admin.save();
        assertTrue(admin.waitForText("צריך למלא שם לעסק."));

        admin.fill(BUSINESS, "");
        admin.save();
        assertTrue(admin.waitForText("צריך למלא עיר"));
        assertTrue(admin.isFormOpen());
    }

    @Test(groups = DEMO, description = "TC-036: invalid location")
    public void invalidLocation() {
        admin.startNewBusiness();
        admin.fill(BUSINESS, "אשדוד");
        admin.setLocation("95, 200");
        admin.save();
        assertTrue(admin.waitForText("המיקום לא נראה תקין"));
        assertTrue(admin.isFormOpen());
    }

    @Test(groups = DEMO, description = "TC-037: hidden business is not listed")
    public void hiddenBusinessIsNotOnSite() {
        admin.addBusiness(BUSINESS, "אשדוד");
        admin.openBusiness(BUSINESS);
        admin.hideBusiness();
        assertTrue(admin.waitForText("מוסתר"));
        assertEquals(searchFor(BUSINESS).getPlacesCount(), 0);
    }

    @Test(groups = DEMO, description = "TC-038: leave without saving")
    public void leavingWithoutSaving() {
        admin.openBusiness("מסעדה לדוגמה א׳");
        admin.rename("שם זמני");

        assertFalse(admin.goBackAndAnswer(false).isEmpty(), "a warning should appear");
        assertEquals(admin.getName(), "שם זמני", "the change should remain after cancelling");

        admin.goBackAndAnswer(true);
        assertTrue(admin.waitForText("מסעדה לדוגמה א׳"));
        assertFalse(admin.getPageText().contains("שם זמני"), "the change should not be saved");
    }

    @Test(groups = DEMO, description = "TC-053: HTML in a business name is escaped")
    public void htmlIsShownAsText() {
        String name = "<b>QA</b><img src=x onerror=alert(1)>";
        admin.addBusiness(name, "אשדוד");
        // An alert would make the following steps fail
        assertEquals(searchFor("QA").getPlaceNames(), List.of(name));
    }

    @Test(groups = DEMO_BUGS, description = "TC-058, BUG-012: business without an image")
    public void businessWithoutImage() {
        admin.addBusiness(BUSINESS, "אשדוד");
        assertTrue(searchFor(BUSINESS).firstPlaceImageIsLoaded(), "a placeholder image should be shown");
    }

    private SearchPage searchFor(String text) {
        SearchPage search = new SearchPage(driver).open(baseUrl);
        search.searchFor(text);
        return search;
    }
}
