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

/** Requirement R1: search and filters. */
public class SearchTest extends BaseTest {
    private SearchPage page;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void openSearch() {
        page = new SearchPage(driver).open(baseUrl);
    }

    @Test(groups = REGRESSION, description = "TC-001: places directory loads")
    public void placesAreLoaded() {
        assertEquals(page.getPlacesCount(), 6, "6 cards on first load");
        assertEquals(page.getShownCount(), 6);
        assertTrue(page.getTotalCount() >= 6);
    }

    @Test(groups = REGRESSION, description = "TC-002: show more places")
    public void showMoreRevealsAllPlaces() {
        int total = page.getTotalCount();
        page.showMore();
        assertEquals(page.getPlacesCount(), total, "all places should be shown");
        assertFalse(page.canShowMore(), "the button should disappear");
    }

    @Test(groups = REGRESSION, description = "TC-003: filter by each category")
    public void categoriesSplitAllPlaces() {
        int total = page.getTotalCount();
        int sum = 0;
        for (String category : List.of("ילדים ומשפחות", "מבוגרים וזוגות", "טיולי טבע", "מסעדות")) {
            page.chooseCategory(category);
            assertTrue(page.getTotalCount() > 0, "no places in category " + category);
            sum += page.getTotalCount();
        }
        assertEquals(sum, total, "each place should belong to exactly one category");
    }

    @Test(groups = REGRESSION, description = "TC-004: search for an existing dish")
    public void searchByFood() {
        int total = page.getTotalCount();
        page.searchFor("פיצה");
        assertTrue(page.getPlacesCount() > 0, "at least one result expected");
        assertTrue(page.getTotalCount() < total, "the search should narrow the list");
    }

    @Test(groups = REGRESSION, description = "TC-005: search without results")
    public void searchWithoutResults() {
        int before = page.getPlacesCount();

        page.searchFor("סושי");
        assertEquals(page.getNoResultsMessage(), "לא מצאנו מקום עם \"סושי\"");
        assertEquals(page.getPlacesCount(), 0, "no places expected");

        page.resetFilters();
        assertEquals(page.getSearchText(), "", "the search box should be cleared");
        assertEquals(page.getPlacesCount(), before, "all places should return");
    }

    @DataProvider
    public Object[][] sameSearch() {
        return new Object[][] {{"TC-006 spaces", "  פיצה  ", "פיצה"}, {"TC-007 vowel marks", "פִּיצָה", "פיצה"}};
    }

    @Test(groups = REGRESSION, dataProvider = "sameSearch", description = "TC-006, TC-007: spaces and Hebrew vowel marks are ignored")
    public void spacesAndNikudAreIgnored(String testCase, String typed, String plain) {
        page.searchFor(plain);
        List<String> expected = page.getPlaceNames();
        assertFalse(expected.isEmpty());

        page.searchFor(typed);
        assertEquals(page.getPlaceNames(), expected, testCase);
    }

    @Test(groups = REGRESSION, description = "TC-008: filter by city")
    public void filterByCity() {
        page.filterByCity("בית שמש");
        List<String> places = page.getPlaceTexts();
        assertFalse(places.isEmpty(), "at least one place expected");
        for (String place : places) {
            assertTrue(place.contains("בית שמש"), "place from another city: " + place);
        }
    }

    @Test(groups = REGRESSION, description = "TC-009: city without places")
    public void cityWithoutPlaces() {
        page.filterByCity("חיפה");
        assertTrue(page.waitForText("עדיין אין לנו מקומות בחיפה"));
        assertTrue(page.getText().contains("הציעו מקום"));
    }

    @Test(groups = KNOWN_BUGS, description = "TC-010, BUG-005: unknown city")
    public void unknownCityDoesNotShowFullList() {
        int total = page.getTotalCount();
        page.filterByCity("אבגדה");
        assertTrue(page.getTotalCount() < total, "the full list is shown as if the filter had worked");
    }

    @Test(groups = REGRESSION, description = "TC-011: combine accessibility, city and category")
    public void filtersWorkTogether() {
        int total = page.getTotalCount();
        page.showAccessibleOnly();
        int accessible = page.getTotalCount();
        page.filterByCity("בית שמש");
        int inCity = page.getTotalCount();
        page.chooseCategory("טיולי טבע");
        int inCategory = page.getTotalCount();

        assertTrue(accessible < total, "accessibility filter");
        assertTrue(inCity < accessible, "city filter");
        assertTrue(inCategory < inCity && inCategory > 0, "category filter");
    }

    @Test(groups = REGRESSION, description = "TC-012: \"near me\" without location permission")
    public void nearMeWithoutPermission() {
        chrome();
        page.searchNearMe();
        assertTrue(page.waitForText("לא קיבלנו הרשאת מיקום"));
        assertEquals(page.getPlacesCount(), 6, "the list should keep working");
    }

    @Test(groups = REGRESSION, description = "TC-013: \"near me\" sorting and maximum distance")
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
            assertEquals(distances, distances.stream().sorted().toList(), "places should be sorted by distance");
            assertTrue(page.getTotalCount() >= before, "a larger distance should not show fewer places");
            before = page.getTotalCount();
        }
        assertTrue(before > 0);
    }

    @Test(groups = KNOWN_BUGS, description = "TC-057, BUG-011: search by full name")
    public void searchByFullName() {
        page.searchFor("מסעדה לדוגמה ב׳");
        assertEquals(page.getPlaceNames(), List.of("מסעדה לדוגמה ב׳"));
    }
}
