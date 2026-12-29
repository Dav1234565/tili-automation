package il.co.tiliapp.pages;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Search page and places directory. */
public class SearchPage extends BasePage {
    private static final String ROOT = "//*[@id='ספריית-מקומות']";
    private static final Pattern COUNTER = Pattern.compile("מוצגים (\\d+) מתוך (\\d+)");
    private static final Pattern DISTANCE = Pattern.compile("([\\d.]+) (ק״מ|מ׳)");

    private final By searchBox = By.cssSelector("input[placeholder^='מה בא לכם']");
    private final By cityBox = By.cssSelector("input[aria-label='סינון לפי עיר או יישוב']");
    private final By accessibleOnly = By.xpath(ROOT + "//button[@role='checkbox']");
    private final By cards = By.cssSelector("[role='list'] > [data-index]");
    private final By cardTitles = By.cssSelector("[role='list'] > [data-index] h3");
    private final By noResultsTitle = By.xpath("//h3[contains(., 'לא מצאנו מקום')]");
    private final By detailsButton = By.xpath(ROOT + "//button[normalize-space(.)='פרטים על העסק']");
    private final By rating = By.cssSelector("[data-index='0'] [aria-label^='דירוג עבור']");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public SearchPage open(String baseUrl) {
        driver.get(baseUrl + "/search");
        waitForPlaces();
        return this;
    }

    public void waitForPlaces() {
        visible(cards);
    }

    // ---- Search and filters ----

    public void searchFor(String text) {
        type(searchBox, text);
        settle();
    }

    public String getSearchText() {
        return driver.findElement(searchBox).getAttribute("value");
    }

    public void filterByCity(String city) {
        type(cityBox, city);
        driver.findElement(cityBox).sendKeys(Keys.TAB);
        settle();
    }

    public void chooseCategory(String category) {
        click(By.xpath(ROOT + "//button[normalize-space(.)='" + category + "']"));
        settle();
    }

    public void showAccessibleOnly() {
        click(accessibleOnly);
        settle();
    }

    public void resetFilters() {
        click(button("איפוס כל הסינונים"));
        waitForPlaces();
    }

    public void showMore() {
        click(button("הצגת עוד מקומות"));
        settle();
    }

    public boolean canShowMore() {
        return exists(button("הצגת עוד מקומות"));
    }

    public void searchNearMe() {
        click(button("קרוב אליי"));
    }

    public void chooseMaxDistance(int index) {
        click(By.xpath("(//*[@aria-label='מרחק מקסימלי']//button)[" + index + "]"));
        settle();
    }

    public int getDistanceOptionsCount() {
        visible(By.xpath("//*[@aria-label='מרחק מקסימלי']"));
        return driver.findElements(By.xpath("//*[@aria-label='מרחק מקסימלי']//button")).size();
    }

    // ---- Results ----

    public int getPlacesCount() {
        return driver.findElements(cards).size();
    }

    public List<String> getPlaceNames() {
        return texts(cardTitles);
    }

    public List<String> getPlaceTexts() {
        return texts(cards);
    }

    /** Total from the "showing 6 of 12" counter. */
    public int getTotalCount() {
        return counter(2);
    }

    public int getShownCount() {
        return counter(1);
    }

    /** Distance in metres shown on each card, in display order. */
    public List<Double> getDistancesInMeters() {
        List<Double> result = new ArrayList<>();
        for (String text : getPlaceTexts()) {
            Matcher m = DISTANCE.matcher(text);
            if (m.find()) {
                result.add(Double.parseDouble(m.group(1)) * (m.group(2).equals("ק״מ") ? 1000 : 1));
            }
        }
        return result;
    }

    public String getNoResultsMessage() {
        return visible(noResultsTitle).getText();
    }

    public String getText() {
        return driver.findElement(By.xpath(ROOT)).getText();
    }

    // ---- First card ----

    public String openFirstPlace() {
        String name = getPlaceNames().get(0);
        click(detailsButton);
        visible(DIALOG);
        return name;
    }

    public void saveOpenPlace() {
        click(button("שמור את המקום"));
        visible(By.xpath("//*[@role='dialog']//button[contains(., 'שמור') and not(normalize-space(.)='שמור את המקום')]"));
    }

    public void openFreeCoupon() {
        click(By.xpath("(" + ROOT + "//button[normalize-space(.)='קופון חינם'])[1]"));
        visible(DIALOG);
    }

    public void rateFirstPlace(int stars) {
        click(By.cssSelector("[data-index='0'] button[aria-label='" + stars + " כוכבים']"));
    }

    public String getFirstPlaceRating() {
        return visible(rating).getAttribute("aria-label");
    }

    public boolean firstPlaceHasBookmarkButton() {
        return exists(By.xpath("//*[@data-index='0']//button[contains(@aria-label, 'שמירת') or contains(., 'שמור')]"));
    }

    public boolean firstPlaceImageIsLoaded() {
        return happens(d -> Boolean.TRUE.equals(js(
            "const i = document.querySelector(\"[data-index='0'] img\"); return !!i && i.complete && i.naturalWidth > 0")), 5);
    }

    // ---- Keyboard ----

    public void openFirstPlaceWithKeyboard() {
        WebElement b = wait.until(ExpectedConditions.presenceOfElementLocated(detailsButton));
        js("arguments[0].focus()", b);
        b.sendKeys(Keys.ENTER);
        visible(DIALOG);
    }

    private int counter(int group) {
        Matcher m = COUNTER.matcher(getText());
        // The counter is hidden when all results are shown, so count the cards
        return m.find() ? Integer.parseInt(m.group(group)) : getPlacesCount();
    }

    /** Filtering is client-side: wait until the number of cards is stable. */
    private void settle() {
        int[] last = {-1, 0};
        wait.until(d -> {
            int now = getPlacesCount();
            last[1] = now == last[0] ? last[1] + 1 : 0;
            last[0] = now;
            return last[1] >= 2;
        });
    }
}
