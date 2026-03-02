package reporting;

import globalVariablen.anwendung.GlobalVariablen;
import baseTest.BaseTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.io.IOException;

public class ScreenshotReporter {

    /**
     * Markiert einen Test als bestanden und fügt einen Screenshot hinzu.
     */
    public static void reportTestPass(String detail, WebDriver webDriver) throws IOException {
        ExtentReport.getTest().info(detail);
        ExtentReport.getTest().pass(
                "",
                MediaEntityBuilder
                        .createScreenCaptureFromPath(ExtentReport.getScreenshotsPath(webDriver))
                        .build()
        );
    }

    /**
     * Gibt eine allgemeine Testinformation im Report aus.
     */
    public static void reportTestInfo(String detail) {
        ExtentReport.getTest().info(detail);
    }

    /**
     * Markiert eine Warnung im Testbericht und fügt einen Screenshot hinzu.
     */
    public static void reportTestWarning(String detail, WebDriver webDriver) throws IOException {
        ExtentReport.getTest().warning(
                detail,
                MediaEntityBuilder
                        .createScreenCaptureFromPath(ExtentReport.getScreenshotsPath(webDriver))
                        .build()
        );
    }

    /**
     * Markiert den Test als fehlgeschlagen (ohne Exception-Objekt).
     */
    public static void reportTestFail(String detail, WebDriver webDriver) throws IOException {
        reportTestFail(detail, webDriver, null);
    }

    /**
     * Markiert den Test als fehlgeschlagen, erstellt einen Screenshot,
     * protokolliert optional die Exception und schlägt den Test im TestNG-Kontext fehl.
     */
    public static void reportTestFail(String detail, WebDriver webDriver, Throwable t) throws IOException {

        GlobalVariablen.TESTSTATUS = false;

        // Markierung des ExtentTests als fehlgeschlagen
        ExtentReport.getTest().getModel().setStatus(Status.FAIL);

        ExtentReport.getTest().fail(
                detail,
                MediaEntityBuilder
                        .createScreenCaptureFromPath(ExtentReport.getScreenshotsPath(webDriver))
                        .build()
        );

        if (t != null) {
            t.printStackTrace();
        }

        try {
            BaseTest.tearDown();
        } catch (Exception ignored) {}

        Assert.fail("Test fehlgeschlagen: " + detail);
    }
}