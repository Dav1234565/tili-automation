package il.co.tiliapp.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.AccountPage;
import il.co.tiliapp.pages.HomePage;
import il.co.tiliapp.pages.SearchPage;
import org.testng.annotations.Test;

/** דרישות R4 ו-R8: התחברות, חשבון וטולי. */
public class AccountTest extends BaseTest {

    @Test(groups = REGRESSION, description = "TC-021: אימייל לא תקין בהתחברות")
    public void invalidEmailIsRejected() {
        new SearchPage(driver).open(baseUrl);
        AccountPage account = new AccountPage(driver);
        account.askForEmailLink("test@test");
        assertTrue(account.waitForText("אינה תקינה"));
    }

    @Test(groups = REGRESSION, description = "TC-022: כניסה ישירה לחשבון בלי התחברות")
    public void accountRequiresLogin() {
        AccountPage account = new AccountPage(driver).open(baseUrl);
        assertTrue(account.asksToLogIn());
        assertFalse(account.showsAccount(), "פרטי החשבון לא אמורים להופיע");
    }

    @Test(groups = DEMO, description = "TC-023: התנתקות")
    public void logOut() {
        logInDemo();
        new HomePage(driver).open(baseUrl);
        AccountPage account = new AccountPage(driver);
        account.logOut();
        assertTrue(account.open(baseUrl).asksToLogIn(), "אחרי התנתקות נדרשת התחברות");
    }

    @Test(groups = DEMO_BUGS, description = "TC-023: \"אחורה\" אחרי התנתקות")
    public void backAfterLogOut() {
        logInDemo();
        new HomePage(driver).open(baseUrl);
        AccountPage account = new AccountPage(driver);
        account.logOut();
        account.waitUntilLoggedOut();
        driver.navigate().back();
        assertFalse(account.showsAccount(), "\"אחורה\" לא אמור לחשוף את החשבון");
    }

    @Test(groups = REGRESSION, description = "TC-040: טולי בלי התחברות")
    public void tuliRequiresLogin() {
        HomePage home = new HomePage(driver).open(baseUrl);
        home.openTuli();
        assertTrue(home.waitForText("התחבר"));
    }
}
