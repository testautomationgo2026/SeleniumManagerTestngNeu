package reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import static globalVariablen.anwendung.GlobalVariablen.TESTERGEBNISSE;

public class ExtentReport {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> tlTest = new ThreadLocal<>();

    /**
     * Initialisiert den ExtentReport-Reporter.
     * Diese Methode wird nur einmal pro Testlauf ausgeführt.
     */
    private static synchronized void initExtent() {
        if (extent == null) {

            new File(TESTERGEBNISSE + "/Image").mkdirs();

            ExtentSparkReporter spark =
                    new ExtentSparkReporter(TESTERGEBNISSE + "/testergebnisse.html");

            spark.config().setDocumentTitle("Testbericht");
            spark.config().setReportName("Automatisierter Testbericht");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);

            extent.setSystemInfo("Umgebung", "Lokal");
            extent.setSystemInfo("Benutzer", System.getProperty("user.name"));
        }
    }

    /**
     * Initialisiert einen neuen Test-Eintrag in Extent.
     *
     * @param name     Testname
     * @param category Kategorie (z. B. Feature, Bereich)
     * @param device   Ausführungsgerät/Browser
     * @param author   Verantwortliche Person
     */
    public static synchronized void initTest(String name, String category, String device, String author) {
        initExtent();

        ExtentTest test = extent.createTest(name)
                .assignCategory(category)
                .assignDevice(device)
                .assignAuthor(author);

        tlTest.set(test);
    }

    /**
     * Gibt das aktuelle ExtentTest-Objekt zurück.
     */
    public static ExtentTest getTest() {
        return tlTest.get();
    }

    /**
     * Entfernt das Testobjekt aus ThreadLocal.
     */
    public static void clearTest() {
        tlTest.remove();
    }

    /**
     * Erstellt einen Screenshot, verkleinert ihn und speichert ihn im Bericht-Verzeichnis.
     *
     * @param driver WebDriver-Instanz
     * @return relativer Bildpfad
     */
    public static String getScreenshotsPath(WebDriver driver) throws IOException {

        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

        String imageDir = TESTERGEBNISSE + "/Image/";
        new File(imageDir).mkdirs();

        String fileName = System.currentTimeMillis() + "_" + Thread.currentThread().getId() + ".png";
        String fullImagePath = imageDir + fileName;

        BufferedImage originalImage = ImageIO.read(source);

        int newWidth = originalImage.getWidth() / 2;
        int newHeight = originalImage.getHeight() / 2;

        Image scaled = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = resized.createGraphics();
        g.drawImage(scaled, 0, 0, null);
        g.dispose();

        ImageIO.write(resized, "png", new File(fullImagePath));

        return "Image/" + fileName;
    }

    /**
     * Schreibt die Extent-Berichte auf die Festplatte.
     */
    public static synchronized void extentFlush() {
        if (extent != null)
            extent.flush();
    }
}