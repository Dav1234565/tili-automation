package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.AdminPage;
import il.co.tiliapp.pages.SearchPage;
import java.util.List;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/** דרישה R7: מסך הניהול. רץ רק מול הדמו המקומי, אף פעם לא מול האתר החי. */
public class AdminTest extends BaseTest {
    private static final String BUSINESS = "עסק בדיקה";
    private AdminPage admin;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void openAdmin() {
        logInDemo();
        admin = new AdminPage(driver).open(baseUrl);
    }

    @Test(groups = DEMO, description = "TC-034: הוספת עסק")
    public void addBusiness() {
        admin.addBusiness(BUSINESS, "אשדוד");
        SearchPage search = searchFor(BUSINESS);
        assertEquals(search.getPlaceNames(), List.of(BUSINESS));
        assertTrue(search.getPlaceTexts().get(0).contains("אשדוד"));
    }

    @Test(groups = DEMO, description = "TC-035: עסק בלי שם או עיר")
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

    @Test(groups = DEMO, description = "TC-036: מיקום לא תקין")
    public void invalidLocation() {
        admin.startNewBusiness();
        admin.fill(BUSINESS, "אשדוד");
        admin.setLocation("95, 200");
        admin.save();
        assertTrue(admin.waitForText("המיקום לא נראה תקין"));
        assertTrue(admin.isFormOpen());
    }

    @Test(groups = DEMO, description = "TC-037: הסתרת עסק")
    public void hiddenBusinessIsNotOnSite() {
        admin.addBusiness(BUSINESS, "אשדוד");
        admin.openBusiness(BUSINESS);
        admin.hideBusiness();
        assertTrue(admin.waitForText("מוסתר"));
        assertEquals(searchFor(BUSINESS).getPlacesCount(), 0);
    }

    @Test(groups = DEMO, description = "TC-038: יציאה בלי שמירה")
    public void leavingWithoutSaving() {
        admin.openBusiness("מסעדה לדוגמה א׳");
        admin.rename("שם זמני");

        assertFalse(admin.goBackAndAnswer(false).isEmpty(), "אמורה להופיע אזהרה");
        assertEquals(admin.getName(), "שם זמני", "אחרי ביטול השינוי נשאר");

        admin.goBackAndAnswer(true);
        assertTrue(admin.waitForText("מסעדה לדוגמה א׳"));
        assertFalse(admin.getPageText().contains("שם זמני"), "השינוי לא אמור להישמר");
    }

    @Test(groups = DEMO, description = "TC-053: הזרקת HTML בשם עסק")
    public void htmlIsShownAsText() {
        String name = "<b>QA</b><img src=x onerror=alert(1)>";
        admin.addBusiness(name, "אשדוד");
        // חלון קופץ היה מכשיל את הפעולות הבאות
        assertEquals(searchFor("QA").getPlaceNames(), List.of(name));
    }

    @Test(groups = DEMO_BUGS, description = "TC-058, BUG-012: עסק בלי תמונה")
    public void businessWithoutImage() {
        admin.addBusiness(BUSINESS, "אשדוד");
        assertTrue(searchFor(BUSINESS).firstPlaceImageIsLoaded(), "אמורה להופיע תמונה חלופית");
    }

    private SearchPage searchFor(String text) {
        SearchPage search = new SearchPage(driver).open(baseUrl);
        search.searchFor(text);
        return search;
    }
}
