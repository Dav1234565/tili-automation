package il.co.tiliapp.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

/** Five-step business sign-up form. Tests never submit it. */
public class BusinessDialog extends BasePage {
    private static final String BOX = "//*[@role='dialog']";
    private final By name = fieldByLabel(BOX, "שם העסק");
    private final By owner = fieldByLabel(BOX, "שם בעל העסק");
    private final By phone = fieldByLabel(BOX, "טלפון");
    private final By email = fieldByLabel(BOX, "אימייל");
    private final By currentStep = By.xpath(BOX + "//button[@aria-current='step']");
    private final By cityBox = By.xpath(BOX + "//input[starts-with(@placeholder, 'התחילו להקליד עיר')]");

    public BusinessDialog(WebDriver driver) {
        super(driver);
    }

    public BusinessDialog fillDetails(String businessName, String ownerName, String phoneNumber, String emailText) {
        type(name, businessName);
        type(owner, ownerName);
        type(phone, phoneNumber);
        type(email, emailText);
        return this;
    }

    public void next() {
        click(dialogButton("להמשך"));
    }

    public void goToDetailsStep() {
        click(By.xpath(BOX + "//button[contains(., 'פרטי העסק')]"));
        visible(name);
    }

    public void fillCategoryAndCity(String category, String city) {
        click(By.xpath(BOX + "//*[@role='combobox']"));
        click(By.xpath("//*[@role='option'][normalize-space(.)='" + category + "']"));
        type(cityBox, city);
        driver.findElement(cityBox).sendKeys(Keys.TAB);
    }

    public String getCity() {
        return value(cityBox);
    }

    public List<String> getDetails() {
        return List.of(value(name), value(owner), value(phone), value(email));
    }

    public boolean isOnStep(String stepName) {
        return happens(d -> d.findElement(currentStep).getText().contains(stepName), 3);
    }

    public int countRequiredErrors() {
        return getDialogText().split("שדה חובה", -1).length - 1;
    }

    private String value(By field) {
        return visible(field).getAttribute("value");
    }
}
