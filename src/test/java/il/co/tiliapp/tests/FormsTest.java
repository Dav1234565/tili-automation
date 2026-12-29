package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import il.co.tiliapp.pages.BusinessDialog;
import il.co.tiliapp.pages.ContactDialog;
import il.co.tiliapp.pages.HomePage;
import java.util.List;
import java.util.Map;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Requirement R6: forms. No test sends a real submission. */
public class FormsTest extends BaseTest {
    private static final String EMAIL = "qa@example.com";

    @DataProvider
    public Object[][] shortMessages() {
        return new Object[][] {{"TC-027 empty", ""}, {"TC-028 four characters", "אבגד"}};
    }

    @Test(groups = REGRESSION, dataProvider = "shortMessages", description = "TC-027, TC-028: empty or too short message")
    public void shortMessageIsBlocked(String testCase, String message) {
        ContactDialog contact = openContact().fill(message, EMAIL);
        contact.send();
        assertTrue(contact.getError().contains("כתבו כמה מילים"), testCase);
    }

    @Test(groups = DEMO, description = "TC-028: five characters are accepted")
    public void fiveCharactersAreAccepted() {
        requireDemo();
        ContactDialog contact = openContact().fill("אבגדה", EMAIL);
        contact.send();
        assertTrue(contact.getError().contains("Supabase"), "the demo should report that the service is not connected");
    }

    @DataProvider
    public Object[][] invalidEmails() {
        return new Object[][] {{"abc"}, {"abc@"}, {"abc@x"}};
    }

    @Test(groups = REGRESSION, dataProvider = "invalidEmails", description = "TC-029: invalid email")
    public void invalidEmailIsBlocked(String email) {
        ContactDialog contact = openContact().fill("[QA] הודעת בדיקה", email);
        contact.send();
        assertTrue(contact.getError().contains("אימייל תקין"));
    }

    @Test(groups = REGRESSION, description = "TC-049: connection lost while sending")
    public void offlineKeepsTheMessage() {
        if (baseUrl.contains("localhost")) {
            throw new SkipException("The demo has no server to disconnect from");
        }
        String message = "[QA] בדיקת ניתוק רשת";
        ContactDialog contact = openContact().fill(message, EMAIL);
        // Also block the endpoint, so nothing is sent even if offline mode fails
        chrome().executeCdpCommand("Network.enable", Map.of());
        chrome().executeCdpCommand("Network.setBlockedURLs", Map.of("urls", List.of("*submit-form*")));
        chrome().executeCdpCommand("Network.emulateNetworkConditions",
            Map.of("offline", true, "latency", 0, "downloadThroughput", 0, "uploadThroughput", 0));

        contact.send();
        assertTrue(contact.getError().contains("אין חיבור"), contact.getError());
        assertEquals(contact.getMessage(), message, "the message should stay in the form");
    }

    @Test(groups = REGRESSION, description = "TC-031: required fields in business sign-up")
    public void businessRequiredFields() {
        BusinessDialog form = openBusiness();
        form.next();
        assertTrue(form.isOnStep("פרטי העסק"));
        assertEquals(form.countRequiredErrors(), 4, "business name, owner name, phone and email");
    }

    @DataProvider
    public Object[][] phones() {
        return new Object[][] {{"12345678", false}, {"abcdefghi", false}, {"0501234567", true}};
    }

    @Test(groups = REGRESSION, dataProvider = "phones", description = "TC-032: phone validation")
    public void phoneValidation(String phone, boolean valid) {
        checkPhone(phone, valid);
    }

    @Test(groups = KNOWN_BUGS, description = "TC-032, BUG-006: phone made of dashes only")
    public void dashesAreNotAPhone() {
        checkPhone("---------", false);
    }

    @Test(groups = REGRESSION, description = "TC-033: going back keeps the entered data")
    public void goingBackKeepsData() {
        BusinessDialog form = openBusiness().fillDetails("עסק בדיקה", "בודק QA", "0501234567", EMAIL);
        form.next();
        assertTrue(form.isOnStep("קטגוריה ומיקום"));
        form.fillCategoryAndCity("אחר", "אשדוד");
        form.next();
        assertTrue(form.isOnStep("כשרות וחבילה"));

        form.goToDetailsStep();
        assertEquals(form.getDetails(), List.of("עסק בדיקה", "בודק QA", "0501234567", EMAIL));
        form.next();
        assertTrue(form.isOnStep("קטגוריה ומיקום"));
        assertEquals(form.getCity(), "אשדוד");
    }

    private void checkPhone(String phone, boolean valid) {
        BusinessDialog form = openBusiness().fillDetails("עסק בדיקה", "בודק QA", phone, EMAIL);
        form.next();
        assertEquals(form.isOnStep("קטגוריה ומיקום"), valid, "advanced to step 2 with phone " + phone);
    }

    private ContactDialog openContact() {
        return new HomePage(driver).open(baseUrl).openContact();
    }

    private BusinessDialog openBusiness() {
        return new HomePage(driver).open(baseUrl).openBusinessForm();
    }
}
