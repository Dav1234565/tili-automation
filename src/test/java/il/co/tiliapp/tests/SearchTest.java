package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.SearchPage;
import java.util.List;
import java.util.Map;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** דרישה R1: חיפוש וסינון מקומות. */
public class SearchTest extends BaseTest {
    private SearchPage page;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void openSearch() {
        page = new SearchPage(driver).open(baseUrl);
    }

    @Test(groups = REGRESSION, description = "TC-001: טעינת ספריית המקומות")
    public void placesAreLoaded() {
        assertEquals(page.getPlacesCount(), 6, "בטעינה ראשונה מוצגים 6 כרטיסים");
        assertEquals(page.getShownCount(), 6);
        assertTrue(page.getTotalCount() >= 6);
    }

    @Test(groups = REGRESSION, description = "TC-002: הצגת עוד מקומות")
    public void showMoreRevealsAllPlaces() {
        int total = page.getTotalCount();
        page.showMore();
        assertEquals(page.getPlacesCount(), total, "כל המקומות אמורים להופיע");
        assertFalse(page.canShowMore(), "הכפתור אמור להיעלם");
    }

    @Test(groups = REGRESSION, description = "TC-003: סינון לפי כל קטגוריה")
    public void categoriesSplitAllPlaces() {
        int total = page.getTotalCount();
        int sum = 0;
        for (String category : List.of("ילדים ומשפחות", "מבוגרים וזוגות", "טיולי טבע", "מסעדות")) {
            page.chooseCategory(category);
            assertTrue(page.getTotalCount() > 0, "אין מקומות בקטגוריה " + category);
            sum += page.getTotalCount();
        }
        assertEquals(sum, total, "כל מקום אמור להופיע בקטגוריה אחת");
    }

    @Test(groups = REGRESSION, description = "TC-004: חיפוש מאכל קיים")
    public void searchByFood() {
        int total = page.getTotalCount();
        page.searchFor("פיצה");
        assertTrue(page.getPlacesCount() > 0, "אמורה להימצא לפחות תוצאה אחת");
        assertTrue(page.getTotalCount() < total, "החיפוש אמור לצמצם את הרשימה");
    }

    @Test(groups = REGRESSION, description = "TC-005: חיפוש בלי תוצאות")
    public void searchWithoutResults() {
        int before = page.getPlacesCount();

        page.searchFor("סושי");
        assertEquals(page.getNoResultsMessage(), "לא מצאנו מקום עם \"סושי\"");
        assertEquals(page.getPlacesCount(), 0, "לא אמורים להופיע מקומות");

        page.resetFilters();
        assertEquals(page.getSearchText(), "", "תיבת החיפוש אמורה להתרוקן");
        assertEquals(page.getPlacesCount(), before, "כל המקומות אמורים לחזור");
    }

    @DataProvider
    public Object[][] sameSearch() {
        return new Object[][] {{"TC-006 רווחים", "  פיצה  ", "פיצה"}, {"TC-007 ניקוד", "פִּיצָה", "פיצה"}};
    }

    @Test(groups = REGRESSION, dataProvider = "sameSearch", description = "TC-006, TC-007: רווחים וניקוד לא משנים את התוצאה")
    public void spacesAndNikudAreIgnored(String testCase, String typed, String plain) {
        page.searchFor(plain);
        List<String> expected = page.getPlaceNames();
        assertFalse(expected.isEmpty());

        page.searchFor(typed);
        assertEquals(page.getPlaceNames(), expected, testCase);
    }

    @Test(groups = REGRESSION, description = "TC-008: סינון לפי עיר")
    public void filterByCity() {
        page.filterByCity("בית שמש");
        List<String> places = page.getPlaceTexts();
        assertFalse(places.isEmpty(), "אמור להימצא לפחות מקום אחד");
        for (String place : places) {
            assertTrue(place.contains("בית שמש"), "מקום מעיר אחרת: " + place);
        }
    }

    @Test(groups = REGRESSION, description = "TC-009: עיר בלי מקומות")
    public void cityWithoutPlaces() {
        page.filterByCity("חיפה");
        assertTrue(page.waitForText("עדיין אין לנו מקומות בחיפה"));
        assertTrue(page.getText().contains("הציעו מקום"));
    }

    @Test(groups = KNOWN_BUGS, description = "TC-010, BUG-005: עיר לא מוכרת")
    public void unknownCityDoesNotShowFullList() {
        int total = page.getTotalCount();
        page.filterByCity("אבגדה");
        assertTrue(page.getTotalCount() < total, "הרשימה המלאה מוצגת כאילו הסינון הצליח");
    }

    @Test(groups = REGRESSION, description = "TC-011: שילוב נגישות, עיר וקטגוריה")
    public void filtersWorkTogether() {
        int total = page.getTotalCount();
        page.showAccessibleOnly();
        int accessible = page.getTotalCount();
        page.filterByCity("בית שמש");
        int inCity = page.getTotalCount();
        page.chooseCategory("טיולי טבע");
        int inCategory = page.getTotalCount();

        assertTrue(accessible < total, "סינון נגישות");
        assertTrue(inCity < accessible, "סינון עיר");
        assertTrue(inCategory < inCity && inCategory > 0, "סינון קטגוריה");
    }

    @Test(groups = REGRESSION, description = "TC-012: \"קרוב אליי\" בלי הרשאת מיקום")
    public void nearMeWithoutPermission() {
        chrome();
        page.searchNearMe();
        assertTrue(page.waitForText("לא קיבלנו הרשאת מיקום"));
        assertEquals(page.getPlacesCount(), 6, "הרשימה אמורה להמשיך לעבוד");
    }

    @Test(groups = REGRESSION, description = "TC-013: \"קרוב אליי\" ומרחק מקסימלי")
    public void nearMeSortsByDistance() {
        chrome().executeCdpCommand("Browser.grantPermissions", Map.of("permissions", List.of("geolocation")));
        chrome().executeCdpCommand("Emulation.setGeolocationOverride",
            Map.of("latitude", 31.75, "longitude", 34.99, "accuracy", 10));
        page.searchNearMe();

        int options = page.getDistanceOptionsCount();
        assertTrue(options > 1);
        int before = 0;
        for (int i = 1; i <= options; i++) {
            page.chooseMaxDistance(i);
            List<Double> distances = page.getDistancesInMeters();
            assertEquals(distances, distances.stream().sorted().toList(), "הרשימה אמורה להיות ממוינת מהקרוב לרחוק");
            assertTrue(page.getTotalCount() >= before, "מרחק גדול יותר לא אמור להציג פחות מקומות");
            before = page.getTotalCount();
        }
        assertTrue(before > 0);
    }

    @Test(groups = KNOWN_BUGS, description = "TC-057, BUG-011: חיפוש לפי שם מלא")
    public void searchByFullName() {
        page.searchFor("מסעדה לדוגמה ב׳");
        assertEquals(page.getPlaceNames(), List.of("מסעדה לדוגמה ב׳"));
    }
}
