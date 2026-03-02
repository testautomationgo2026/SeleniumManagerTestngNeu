package baseTest;

import globalVariablen.anwendung.GlobalVariablen;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.*;

import java.io.File;

import static reporting.ExtentReport.extentFlush;

public class BaseTest {

    private static final ThreadLocal<WebDriver> THREAD_DRIVER  = new ThreadLocal<>();
    private static final ThreadLocal<String>     THREAD_BROWSER = new ThreadLocal<>();
    protected WebDriver driver;

    private boolean initialCleanupDone = false;

    // -------------------------------------------------------
    // SUITE-INITIALISIERUNG / VORBEREITUNG
    // -------------------------------------------------------

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        System.out.println("📌 TestSuite gestartet...");
        deleteOutputFoldersBeforeSuite();
    }

    private void deleteOutputFoldersBeforeSuite() {

        if (initialCleanupDone) return;

        String root = System.getProperty("user.dir");

        File[] toDelete = new File[] {
                new File(root, "testergebnisse"),
                new File(root, "test-output"),
                new File(root + File.separator + "target"
                        + File.separator + "surefire-reports"),
                new File(root, "allure-results")
        };

        for (File f : toDelete) {
            System.out.println("🗑 Lösche Ordner: " + f.getAbsolutePath());
            if (!f.exists()) {
                System.out.println("ℹ Ordner nicht gefunden, übersprungen: " + f.getName());
                continue;
            }
            try {
                FileUtils.cleanDirectory(f);
                FileUtils.deleteDirectory(f);
                System.out.println("✔ Ordner gelöscht: " + f.getName());
            } catch (Exception e) {
                System.out.println("✖ Fehler beim Löschen von " + f.getName());
                System.out.println("   Grund: " + e.getMessage());
            }
        }

        initialCleanupDone = true;
    }

    // -------------------------------------------------------
    // KLASSEN-SETUP MIT PARAMETERN (RICHTIGER ZEITPUNKT!)
    // -------------------------------------------------------

    @Parameters({"browser", "headless"})
    @BeforeClass(alwaysRun = true)
    public void setupClass(
            @Optional("chrome") String browser,
            @Optional("false") String headless
    ) {
        // WICHTIG: Parametrisiert initialisieren
        setup(browser.toLowerCase(), Boolean.parseBoolean(headless));
        driver = getDriver();
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod() {
        System.out.println("➡️ Test gestartet...");
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod() {
        System.out.println("⬅️ Test beendet...");
        // ExtentTest aus ThreadLocal entfernen, damit kein Überschreiben zwischen Methoden passiert
        reporting.ExtentReport.clearTest();
    }

    @AfterClass(alwaysRun = true)
    public void teardownClass() {
        tearDown();
    }

    // Optional, wenn du NACH JEDEM <test>-Block (aus testng.xml) hart schließen willst:
    // @AfterTest(alwaysRun = true)
    // public void afterTest() {
    //     // Zusätzlicher Hard-Reset je <test>-Block
    //     tearDown();
    // }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        extentFlush();
    }

    // -------------------------------------------------------
    // DRIVER MANAGEMENT (MIT BROWSER-WECHSEL-LOGIK)
    // -------------------------------------------------------

    public static void setup(String requestedBrowser, boolean headless) {

        String req = requestedBrowser.toLowerCase();
        String current = THREAD_BROWSER.get();
        WebDriver existing = THREAD_DRIVER.get();

        // Fall 1: Es gibt bereits einen Driver im gleichen Thread
        if (existing != null) {
            try {
                existing.getWindowHandle(); // prüft, ob noch gültig
                if (current != null && current.equals(req)) {
                    // Gleiches Browser-Target -> Reuse
                    return;
                } else {
                    // Anderer Browser angefordert -> schließen & neu erstellen
                    try { existing.quit(); } catch (Exception ignored) {}
                    THREAD_DRIVER.remove();
                    THREAD_BROWSER.remove();
                }
            } catch (Exception e) {
                // vorhandener Driver ist ungültig -> entfernen
                try { existing.quit(); } catch (Exception ignored) {}
                THREAD_DRIVER.remove();
                THREAD_BROWSER.remove();
            }
        }

        // Neuen Driver erstellen
        WebDriver created = createDriver(req, headless);
        THREAD_DRIVER.set(created);
        THREAD_BROWSER.set(req);

        // Optional globale Info (falls anderswo erwartet)
        GlobalVariablen.BROWSER = req;
    }

    public static WebDriver getDriver() {
        WebDriver d = THREAD_DRIVER.get();
        if (d == null)
            throw new IllegalStateException("WebDriver wurde nicht initialisiert.");
        return d;
    }

    public static String getBrowser() {
        String b = THREAD_BROWSER.get();
        if (b != null) return b;
        return "chrome"; // Fallback
    }

    public static void tearDown() {
        WebDriver d = THREAD_DRIVER.get();
        if (d != null) {
            try { d.quit(); } catch (Exception ignored) {}
            THREAD_DRIVER.remove();
        }
        THREAD_BROWSER.remove();
    }

    // -------------------------------------------------------
    // DRIVER ERSTELLUNG
    // -------------------------------------------------------

    private static WebDriver createDriver(String browser, boolean headless) {
        return switch (browser) {
            case "firefox" -> firefox(headless);
            case "edge"    -> edge(headless);
            default        -> chrome(headless);
        };
    }

    private static WebDriver chrome(boolean headless) {
        ChromeOptions o = new ChromeOptions();
        if (headless)
            o.addArguments("--headless=new", "--window-size=1920,1080");
        else
            o.addArguments("start-maximized");
        return new ChromeDriver(o);
    }

    private static WebDriver firefox(boolean headless) {
        FirefoxOptions o = new FirefoxOptions();
        if (headless)
            o.addArguments("-headless");
        return new FirefoxDriver(o);
    }

    private static WebDriver edge(boolean headless) {
        EdgeOptions o = new EdgeOptions();
        if (headless)
            o.addArguments("--headless=new");
        return new EdgeDriver(o);
    }

    // -------------------------------------------------------
    // DRIVER ACCESS
    // -------------------------------------------------------

    protected WebDriver useDriver() {
        if (driver == null)
            driver = getDriver();
        return driver;
    }
}