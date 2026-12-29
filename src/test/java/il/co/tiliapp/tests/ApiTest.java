package il.co.tiliapp.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/** Requirement R11: the API rejects invalid submissions. Nothing is created on the server. */
@Listeners(GroupFilter.class)
public class ApiTest {

    @DataProvider
    public Object[][] invalidForms() {
        return new Object[][] {
            {"TC-050", "{\"topic\":\"xyz\",\"message\":\"test\"}", "נושא הפנייה אינו תקין"},
            {"TC-051", "{\"topic\":\"feedback\"}", "הפנייה ריקה"},
            {"TC-052", "{\"topic\":\"feedback\",\"message\":\"test\",\"email\":\"abc\"}", "כתובת האימייל אינה תקינה"},
        };
    }

    @Test(groups = "api", dataProvider = "invalidForms", description = "TC-050 to TC-052: invalid submission is rejected")
    public void invalidFormIsRejected(String testCase, String body, String error) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(setting("TILI_API_URL") + "/functions/v1/submit-form"))
            .header("Content-Type", "application/json")
            .header("Origin", "https://tiliapp.co.il")
            .header("apikey", setting("TILI_API_KEY"))
            .header("Authorization", "Bearer " + setting("TILI_API_KEY"))
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(response.statusCode(), 400, testCase);
        assertTrue(response.body().contains(error), testCase + ": " + response.body());
    }

    private static String setting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SkipException("Missing environment variable: " + name);
        }
        return value;
    }
}
