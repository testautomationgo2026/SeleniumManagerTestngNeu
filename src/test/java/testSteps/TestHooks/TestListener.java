package testSteps.TestHooks;

import baseTest.BaseTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import reporting.ExtentReport;

public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        // Extent-Test automatisch je Methode initialisieren (falls nicht bereits im Test geschehen)
        if (ExtentReport.getTest() == null) {
            String testName   = result.getMethod().getMethodName();
            String category   = result.getTestClass().getName();
            String device     = BaseTest.getBrowser(); // Thread-lokal, korrekt pro Test
            String author     = System.getProperty("user.name");

        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        try {
            WebDriver driver = BaseTest.getDriver();

            String screenshotPath = ExtentReport.getScreenshotsPath(driver);
            ExtentReport.getTest().fail(
                    "Test fehlgeschlagen: " + (result.getThrowable() != null ? result.getThrowable().getMessage() : "Unbekannter Fehler"),
                    MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build()
            );
        } catch (Exception e) {
            System.out.println("Fehler beim Erfassen des Screenshots: " + e.getMessage());
        }

        if (result.getThrowable() != null) {
            ExtentReport.getTest().fail(result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        int gesamt        = context.getAllTestMethods().length;
        int bestanden     = context.getPassedTests().size();
        int fehlgeschlagen= context.getFailedTests().size();
        int uebersprungen = context.getSkippedTests().size();

        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📊 TestSuite Zusammenfassung:");
        System.out.println("➡️  Gesamt ausgeführte Tests : " + gesamt);
        System.out.println("✅  Bestanden                : " + bestanden);
        System.out.println("❌  Fehlgeschlagen           : " + fehlgeschlagen);
        System.out.println("⏭️  Übersprungen             : " + uebersprungen);

        if (fehlgeschlagen > 0) {
            System.out.println("\n❗ Fehlgeschlagene Tests:");
            context.getFailedTests().getAllResults().forEach(failedTest ->
                    System.out.println(
                            failedTest.getTestClass().getName()
                                    + "   •  Methode: " + failedTest.getMethod().getMethodName()
                    )
            );
        }

        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }
}