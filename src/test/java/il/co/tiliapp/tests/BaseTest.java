package il.co.tiliapp.tests;

import il.co.tiliapp.pages.AccountPage;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/** Starts a clean browser for each test and saves a screenshot on failure. */
@Listeners(GroupFilter.class)
public abstract class BaseTest {
    protected static final String REGRESSION = "regression";
    protected static final String KNOWN_BUGS = "known-bugs";
    protected static final String DEMO = "demo";
    protected static final String DEMO_BUGS = "demo-bugs";

    protected final String baseUrl = System.getProperty("baseUrl", "https://tiliapp.co.il");
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        boolean headless = Boolean.getBoolean("headless");
        switch (System.getProperty("browser", "chrome")) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--width=1280", "--height=900");
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
            }
            case "safari" -> driver = new SafariDriver();
            default -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--window-size=1280,900");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                // Block location requests unless a test grants the permission
                options.setExperimentalOption("prefs", Map.of("profile.default_content_setting_values.geolocation", 2));
                driver = new ChromeDriver(options);
            }
        }
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) throws IOException {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                Path file = Path.of("target", "screenshots", result.getName() + ".png");
                Files.createDirectories(file.getParent());
                Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            }
        } catch (org.openqa.selenium.WebDriverException e) {
            System.err.println("Screenshot not saved: " + e.getMessage());
        } finally {
            driver.quit();
            driver = null;
        }
    }

    /** Chrome-only features: mobile emulation, geolocation and network control. */
    protected ChromeDriver chrome() {
        if (driver instanceof ChromeDriver chrome) {
            return chrome;
        }
        throw new SkipException("Requires Chrome");
    }

    protected void useMobileScreen() {
        chrome().executeCdpCommand("Emulation.setDeviceMetricsOverride",
            Map.of("width", 375, "height", 812, "deviceScaleFactor", 2, "mobile", true));
        chrome().executeCdpCommand("Emulation.setTouchEmulationEnabled", Map.of("enabled", true, "maxTouchPoints", 5));
    }

    /** Slow mobile network, to expose timing defects. */
    protected void useSlowNetwork() {
        chrome().executeCdpCommand("Network.enable", Map.of());
        chrome().executeCdpCommand("Network.emulateNetworkConditions",
            Map.of("offline", false, "latency", 300, "downloadThroughput", 200_000, "uploadThroughput", 100_000));
    }

    /** Admin and simulated login exist only locally. Guards production from changes. */
    protected void requireDemo() {
        String host = java.net.URI.create(baseUrl).getHost();
        if (!"localhost".equals(host) && !"127.0.0.1".equals(host)) {
            throw new SkipException("Runs against the local demo only");
        }
    }

    protected void logInDemo() {
        requireDemo();
        new AccountPage(driver).open(baseUrl).logInDemo();
    }
}
