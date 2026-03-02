package testSteps.google;

import baseTest.BaseTest;
import globalVariablen.anwendung.GlobalVariablen;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import reporting.ExtentReport;
import reporting.ScreenshotReporter;

public class GoogleTest extends BaseTest {

    @Test
    public void googleTest() throws Exception {
        WebDriver driver = useDriver();
        ExtentReport.initTest("Google Search Test", "Google", GlobalVariablen.BROWSER, "Cem Tan");
        driver.get("https://www.google.com");
        Thread.sleep(15000);
        Assert.assertEquals(driver.getTitle(),"Google");
        ScreenshotReporter.reportTestPass("Seite erfolgreich geladen", driver);
    }
}