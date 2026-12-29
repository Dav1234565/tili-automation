package il.co.tiliapp.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** עמוד החשבון וחלון ההתחברות. */
public class AccountPage extends BasePage {
    private static final String ACCOUNT_CONTENT = "המסלול שלך";

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public AccountPage open(String baseUrl) {
        driver.get(baseUrl + "/account");
        return this;
    }

    public boolean asksToLogIn() {
        return happens(d -> exists(button("המשך עם Google")), 10);
    }

    public boolean showsAccount() {
        return happens(d -> getPageText().contains(ACCOUNT_CONTENT), 3);
    }

    /** עובד רק בדמו המקומי, שם ההתחברות מדומה. */
    public void logInDemo() {
        click(button("המשך עם Google"));
        wait.until(d -> getPageText().contains(ACCOUNT_CONTENT));
    }

    public void logOut() {
        click(By.xpath("//button[contains(@aria-label, 'תפריט החשבון') or contains(., 'תפריט החשבון')]"));
        click(By.xpath("//*[normalize-space(text())='התנתקות']"));
    }

    public void waitUntilLoggedOut() {
        visible(button("התחברות"));
    }

    public void askForEmailLink(String email) {
        click(By.xpath("(//button[normalize-space(.)='התחברות'])[1]"));
        click(dialogButton("המשך עם אימייל"));
        type(By.cssSelector("[role='dialog'] input[type='email']"), email);
        click(dialogButton("שליחת קישור כניסה"));
    }
}
