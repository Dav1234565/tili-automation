package il.co.tiliapp.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** מסך הניהול. נבדק רק בדמו המקומי. */
public class AdminPage extends BasePage {
    private final By name = fieldByLabel("", "שם העסק");
    private final By city = fieldByLabel("", "עיר או יישוב");
    private final By location = fieldByLabel("", "מיקום במפה");
    private final By published = By.xpath("//label[contains(., 'להציג את העסק באתר')]//input");
    private final By addToSite = button("הוספה לאתר");

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    public AdminPage open(String baseUrl) {
        driver.get(baseUrl + "/admin");
        visible(button("הוספת עסק"));
        return this;
    }

    public void startNewBusiness() {
        click(button("הוספת עסק"));
        visible(name);
    }

    public void fill(String businessName, String cityName) {
        type(name, businessName);
        type(city, cityName);
    }

    public void setLocation(String text) {
        type(location, text);
    }

    public void save() {
        click(addToSite);
    }

    public void addBusiness(String businessName, String cityName) {
        startNewBusiness();
        fill(businessName, cityName);
        save();
        wait.until(d -> getPageText().contains("נוסף לאתר"));
    }

    public boolean isFormOpen() {
        return exists(addToSite);
    }


    public void openBusiness(String businessName) {
        click(By.xpath("//button[contains(., \"" + businessName + "\")]"));
        visible(name);
    }

    public void hideBusiness() {
        click(published);
        click(button("שמירת שינויים"));
    }

    public void rename(String newName) {
        type(name, newName);
    }

    public String getName() {
        return visible(name).getAttribute("value");
    }

    /** לוחץ "חזרה לרשימה" ועונה לאזהרה. מחזיר את הטקסט שלה. */
    public String goBackAndAnswer(boolean leave) {
        click(button("חזרה לרשימה"));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        if (leave) {
            alert.accept();
        } else {
            alert.dismiss();
        }
        return text;
    }
}
