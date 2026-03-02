package datenBank;

import globalVariablen.anwendung.GlobalVariablen;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * DBVerbindung:
 * Diese Klasse stellt eine Verbindung zu einer Oracle-Datenbank her.
 *
 * Sie enthält:
 * - eine statische Verbindungsvariable (Connection)
 * - Methoden zum Öffnen und Schließen der Datenbankverbindung
 *
 * Die Methode "connection()" baut eine Verbindung anhand der
 * in GlobalVariablen gespeicherten Parameter (URL, Benutzer, Passwort) auf.
 *
 * Die Methode "closeConnection()" schließt die bestehende Verbindung sicher.
 */
public class DBVerbindung {

    /** Statische Variable für die Datenbankverbindung */
    public static Connection conn;

    /**
     * Öffnet die Verbindung zur Oracle-Datenbank.
     */
    public void connection() {
        try {
            // Laden des Oracle JDBC-Treibers
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // Aufbau der Verbindung mithilfe der globalen Verbindungsparameter
            conn = DriverManager.getConnection(
                    GlobalVariablen.DB_URL,
                    GlobalVariablen.DB_BENUTZER,
                    GlobalVariablen.DB_PASSWORT
            );

        } catch (Exception e) {
            // Fehlermeldung bei Verbindungsproblemen
            System.out.println("Fehler beim Aufbau der Datenbankverbindung: " + e.getMessage());
        }
    }

    /**
     * Schließt die bestehende Datenbankverbindung.
     */
    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();  // Verbindung schließen
            }
        } catch (Exception e) {
            // Fehlermeldung bei Problemen beim Schließen
            System.out.println("Fehler beim Schließen der Datenbankverbindung: " + e.getMessage());
        }
    }
}