package il.co.tiliapp.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.AccountPage;
import il.co.tiliapp.pages.HomePage;
import il.co.tiliapp.pages.SearchPage;
import org.testng.annotations.Test;

/** Requirements R4 and R8: login, account and chat assistant. */
public class AccountTest extends BaseTest {

    @Test(groups = REGRESSION, description = "TC-021: invalid email on login")
    public void invalidEmailIsRejected() {
        new SearchPage(driver).open(baseUrl);
        AccountPage account = new AccountPage(driver);
        account.askForEmailLink("test@test");
        assertTrue(account.waitForText("אינה תקינה"));
    }

    @Test(groups = REGRESSION, description = "TC-022: account page requires login")
    public void accountRequiresLogin() {
        AccountPage account = new AccountPage(driver).open(baseUrl);
        assertTrue(account.asksToLogIn());
        assertFalse(account.showsAccount(), "account details should not be shown");
    }

    @Test(groups = DEMO, description = "TC-023: log out")
    public void logOut() {
        logInDemo();
        new HomePage(driver).open(baseUrl);
        AccountPage account = new AccountPage(driver);
        account.logOut();
        assertTrue(account.open(baseUrl).asksToLogIn(), "login should be required after logging out");
    }

    @Test(groups = DEMO_BUGS, description = "TC-023: browser Back after logging out")
    public void backAfterLogOut() {
        logInDemo();
        new HomePage(driver).open(baseUrl);
        AccountPage account = new AccountPage(driver);
        account.logOut();
        account.waitUntilLoggedOut();
        driver.navigate().back();
        assertFalse(account.showsAccount(), "Back should not reveal the account");
    }

    @Test(groups = REGRESSION, description = "TC-040: chat assistant requires login")
    public void tuliRequiresLogin() {
        HomePage home = new HomePage(driver).open(baseUrl);
        home.openTuli();
        assertTrue(home.waitForText("התחבר"));
    }
}
