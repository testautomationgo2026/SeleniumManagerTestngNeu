package testSteps.google;

import baseTest.BaseTest;
import globalVariablen.anwendung.GlobalVariablen;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import reporting.ExtentReport;
import reporting.ScreenshotReporter;


public class GoogleTestFailed extends BaseTest {
    @Test
    public void googleSearchTestFailed() throws Exception {

        WebDriver driver = useDriver();

        ExtentReport.initTest(
                "Google Search Test - FAILED",
                "GoogleTestFailed",
                GlobalVariablen.BROWSER,
                "Cem Tan"
        );

        driver.get("https://www.google.com");
        driver.findElement(By.id("as")).click();

        Assert.assertEquals(driver.getTitle(),"avb");

        ScreenshotReporter.reportTestInfo("GoogleTestFailed geöffnet");
        ScreenshotReporter.reportTestPass("GoogleTestFailed erfolgreich geladen", driver);
    }

}