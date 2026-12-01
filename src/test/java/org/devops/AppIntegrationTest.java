package org.devops;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * End-to-end integration tests: every one of the 32 reports is run through
 * the console menu against the real MySQL world database.
 *
 * Requires the database (see TEST_DB_URL / TEST_DB_USER / TEST_DB_PASSWORD).
 */
class AppIntegrationTest {

    private static final String URL = System.getenv().getOrDefault(
            "TEST_DB_URL",
            "jdbc:mysql://localhost:33060/world?allowPublicKeyRetrieval=true&useSSL=false");
    private static final String USER = System.getenv().getOrDefault("TEST_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("TEST_DB_PASSWORD", "example");

    private static Connection connection;

    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeAll
    static void openConnection() throws Exception {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @AfterAll
    static void closeConnection() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // ----- Helpers -----

    private static Scanner input(String... lines) {
        String text = String.join("\n", lines) + "\n";
        return new Scanner(
                new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
    }

    private String runMenu(String... lines) {
        new App(input(lines), connection).runMenu();
        return captured.toString(StandardCharsets.UTF_8);
    }

    private static int count(String text, String part) {
        int count = 0;
        int index = text.indexOf(part);
        while (index >= 0) {
            count++;
            index = text.indexOf(part, index + part.length());
        }
        return count;
    }

    private static void assertReportsFinished(String output, int expected, int... reportIds) {
        for (int id : reportIds) {
            String header = String.format("[US-%02d]", id);
            assertTrue(output.contains(header), "Missing report header " + header);
        }
        assertEquals(expected, count(output, "REPORT EXECUTION FINISHED"));
        assertFalse(output.contains("REPORT EXECUTION FAILED"));
        assertFalse(output.contains("failed:"), "No report query should fail against the real database.");
    }

    /** Formats a number the same way the application does (e.g. 1,277,558,000). */
    private static String population(long value) {
        return String.format("Population: %,d", value);
    }

    // ----- Connection -----

    @Test
    void connectAndDisconnectWithRealDatabase() {
        App app = new App(input());

        assertTrue(app.connect(URL, USER, PASSWORD, 1, 0));
        assertNotNull(app.getConnection());

        app.disconnect();

        String output = captured.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Successfully connected to the world database."));
        assertTrue(output.contains("Disconnected from database."));
    }

    @Test
    void mainRunsTheWholeApplication() {
        // main() reads DB_URL. It is set in GitHub Actions; skipped if not set locally.
        assumeTrue(System.getenv("DB_URL") != null, "DB_URL not set - skipping main() test.");

        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8)));
            App.main(new String[0]);
        } finally {
            System.setIn(originalIn);
        }

        String output = captured.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Successfully connected to the world database."));
        assertTrue(output.contains("Thank you for using the application. Goodbye!"));
        assertTrue(output.contains("Disconnected from database."));
    }

    // ----- Reports through the menu -----

    @Test
    void menuShowsConnectedStatus() {
        String output = runMenu("0");

        assertTrue(output.contains("Database Status : CONNECTED"));
    }

    @Test
    void allCountryReportsRunThroughTheMenu() {
        String output = runMenu(
                "1",
                "1", "",
                "2", "Asia", "",
                "3", "Caribbean", "",
                "4", "5", "",
                "5", "Europe", "3", "",
                "6", "Southeast Asia", "3", "",
                "0", "0");

        assertReportsFinished(output, 6, 1, 2, 3, 4, 5, 6);
        assertTrue(output.contains("China"));
        assertTrue(output.contains("Peking"));
    }

    @Test
    void allCityReportsRunThroughTheMenu() {
        String output = runMenu(
                "2",
                "1", "",
                "2", "Africa", "",
                "3", "Caribbean", "",
                "4", "China", "",
                "5", "California", "",
                "6", "5", "",
                "7", "Asia", "3", "",
                "8", "Caribbean", "3", "",
                "9", "China", "3", "",
                "10", "California", "3", "",
                "0", "0");

        assertReportsFinished(output, 10, 7, 8, 9, 10, 11, 12, 13, 14, 31, 32);
        assertTrue(output.contains("Mumbai (Bombay)"));
        assertTrue(output.contains("Los Angeles"));
    }

    @Test
    void allCapitalCityReportsRunThroughTheMenu() {
        String output = runMenu(
                "3",
                "1", "",
                "2", "Asia", "",
                "3", "Caribbean", "",
                "4", "5", "",
                "5", "Asia", "3", "",
                "6", "Caribbean", "3", "",
                "0", "0");

        assertReportsFinished(output, 6, 15, 16, 17, 18, 19, 20);
        assertTrue(output.contains("Seoul"));
    }

    @Test
    void allPopulationReportsRunThroughTheMenu() {
        String output = runMenu(
                "4",
                "1", "",
                "2", "",
                "3", "",
                "4", "",
                "5", "Asia", "",
                "6", "Caribbean", "",
                "7", "China", "",
                "8", "California", "",
                "9", "Peking", "",
                "0", "0");

        assertReportsFinished(output, 9, 21, 22, 23, 24, 25, 26, 27, 28, 29);
        assertTrue(output.contains("World"));
        // Values from the world database.
        assertTrue(output.contains(population(1_277_558_000L)), "US-27: population of China");
        assertTrue(output.contains(population(16_716_706L)), "US-28: population of California");
        assertTrue(output.contains(population(7_472_000L)), "US-29: population of Peking");
    }

    @Test
    void unknownRegionShowsNoValueMessage() {
        // Bug fix: a misspelt region used to show "Population: 0".
        String output = runMenu("4", "6", "Caribean", "", "0", "0");

        assertTrue(output.contains("No matching population value was found."));
        assertFalse(output.contains(population(0L)));
    }

    @Test
    void cityNameSharedByTwoCountriesShowsBothCities() {
        // Bug fix: only the first "Birmingham" (United Kingdom) used to be shown.
        String output = runMenu("4", "9", "Birmingham", "", "0", "0");

        assertTrue(output.contains("2 cities have this name:"));
        assertTrue(output.contains("Birmingham, United Kingdom (England) - " + population(1_013_000L)));
        assertTrue(output.contains("Birmingham, United States (Alabama) - " + population(242_820L)));
    }

    @Test
    void unknownCityShowsNoValueMessage() {
        String output = runMenu("4", "9", "No Such City", "", "0", "0");

        assertTrue(output.contains("No matching population value was found."));
    }

    @Test
    void unknownContinentShowsNoValueMessage() {
        String output = runMenu("4", "5", "Atlantis", "", "0", "0");

        assertTrue(output.contains("No matching population value was found."));
    }

    @Test
    void languageReportRunsThroughTheMenu() {
        String output = runMenu("5", "1", "", "0", "0");

        assertReportsFinished(output, 1, 30);
        assertTrue(output.contains("Chinese"));
        assertTrue(output.contains("English"));
        assertTrue(output.contains("Hindi"));
        assertTrue(output.contains("Spanish"));
        assertTrue(output.contains("Arabic"));
    }
}