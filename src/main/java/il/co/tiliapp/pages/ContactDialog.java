package il.co.tiliapp.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** חלון "צור קשר". */
public class ContactDialog extends BasePage {
    private static final String BOX = "//*[@role='dialog']";
    private final By message = fieldByLabel(BOX, "ההודעה");
    private final By email = fieldByLabel(BOX, "אימייל לחזרה");
    private final By error = By.xpath(BOX + "//*[@role='alert']");

    public ContactDialog(WebDriver driver) {
        super(driver);
    }

    public ContactDialog fill(String messageText, String emailText) {
        type(message, messageText);
        type(email, emailText);
        return this;
    }

    public void send() {
        click(dialogButton("שליחה"));
    }

    public String getError() {
        return visible(error).getText();
    }

    public String getMessage() {
        return visible(message).getAttribute("value");
    }
}
