package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.HomePage;
import il.co.tiliapp.pages.NotFoundPage;
import il.co.tiliapp.pages.SavedPage;
import il.co.tiliapp.pages.SearchPage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Requirement R10: navigation, layout and compatibility. */
public class NavigationTest extends BaseTest {

    @DataProvider
    public Object[][] pages() {
        return new Object[][] {{"/"}, {"/search"}, {"/saved"}};
    }

    @Test(groups = REGRESSION, dataProvider = "pages", description = "TC-046: no horizontal scrolling on mobile")
    public void noSidewaysScrollOnMobile(String path) {
        useMobileScreen();
        driver.get(baseUrl + path);
        new HomePage(driver).waitForText("Tili");
        Object moved = ((JavascriptExecutor) driver).executeScript(
            "scrollTo({left: 500, behavior: 'instant'}); const x = Math.abs(scrollX); scrollTo(0, 0); return x");
        assertEquals(((Number) moved).intValue(), 0, "the page scrolled sideways");
    }

    @Test(groups = KNOWN_BUGS, description = "TC-046, BUG-014: accessibility button does not cover the title")
    public void savedTitleIsNotCovered() {
        useMobileScreen();
        assertTrue(!new SavedPage(driver).open(baseUrl).isTitleCovered(), "the button covers the title");
    }

    @Test(groups = REGRESSION, description = "TC-048: unknown URL shows the not-found page")
    public void notFoundPage() {
        NotFoundPage page = new NotFoundPage(driver).open(baseUrl);
        assertTrue(page.getPageText().contains("הדף המבוקש לא נמצא"));
        assertTrue(page.hasWayHome());
    }

    @Test(groups = KNOWN_BUGS, description = "TC-048, BUG-016: unknown URL returns status 404")
    public void notFoundStatusCode() throws IOException, InterruptedException {
        HttpResponse<Void> response = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/nope")).build(), HttpResponse.BodyHandlers.discarding());
        assertEquals(response.statusCode(), 404);
    }

    @Test(groups = KNOWN_BUGS, description = "TC-056, BUG-004: search from the 404 page")
    public void searchFromNotFoundPage() {
        new NotFoundPage(driver).open(baseUrl).searchFor("פיצה");
        SearchPage search = new SearchPage(driver);
        search.waitForPlaces();
        assertEquals(search.getSearchText(), "פיצה", "the search text was not passed to the results");
    }

    @DataProvider
    public Object[][] topMenu() {
        return new Object[][] {{"קופונים חמים", "קופונים-חמים"}, {"לבעלי עסקים", "הצטרפות-עסקים"}, {"שאלות נפוצות", "שאלות-נפוצות-וטיפים"}};
    }

    @Test(groups = REGRESSION, dataProvider = "topMenu", description = "TC-054: top menu from the home page")
    public void topMenuFromHome(String item, String section) {
        HomePage home = new HomePage(driver).open(baseUrl);
        home.clickTopMenu(item);
        assertTrue(home.isSectionInView(section), item);
    }

    @Test(groups = KNOWN_BUGS, dataProvider = "topMenu", description = "TC-054, BUG-002: top menu from the search page")
    public void topMenuFromSearch(String item, String section) {
        new SearchPage(driver).open(baseUrl);
        HomePage menu = new HomePage(driver);
        menu.clickTopMenu(item);
        assertTrue(menu.isSectionInView(section), item);
    }

    @DataProvider
    public Object[][] bottomMenu() {
        return new Object[][] {{"קופונים", "קופונים-חמים"}, {"לעסקים", "הצטרפות-עסקים"}};
    }

    @Test(groups = KNOWN_BUGS, dataProvider = "bottomMenu", description = "TC-055, BUG-003: bottom menu from the search page")
    public void bottomMenuFromSearch(String item, String section) {
        useMobileScreen();
        new SearchPage(driver).open(baseUrl);
        useSlowNetwork();
        HomePage menu = new HomePage(driver);
        menu.clickBottomMenu(item);
        menu.waitForPlaces();
        assertTrue(menu.isSectionInView(section), item);
    }

    @Test(groups = REGRESSION, description = "TC-063: site font (Rubik) is loaded")
    public void siteFontIsLoaded() {
        assertTrue(new HomePage(driver).open(baseUrl).isFontLoaded("Rubik"), "a fallback font is shown instead of Rubik");
    }
}
