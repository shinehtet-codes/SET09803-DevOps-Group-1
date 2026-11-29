package org.devops;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests that run every one of the 32 reports through the menu
 * using a simulated database that always fails.
 *
 * They check that every menu path reads the right inputs and that a
 * database failure never crashes the application.
 */
class AppReportExecutionUnitTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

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

    private String runMenu(Connection connection, String... lines) {
        String input = String.join("\n", lines) + "\n";
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8
        );
        new App(scanner, connection).runMenu();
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

    private static void assertReportHeaders(String output, int... reportIds) {
        for (int id : reportIds) {
            String header = String.format("[US-%02d]", id);
            assertTrue(output.contains(header), "Missing report header " + header);
        }
    }

    @Test
    void allCountryReportsHandleDatabaseFailure() {
        String output = runMenu(FailingConnection.throwingSqlException(),
                "1",
                "1", "",
                "2", "Asia", "",
                "3", "Caribbean", "",
                "4", "5", "",
                "5", "Europe", "3", "",
                "6", "Southeast Asia", "3", "",
                "0", "0");

        assertReportHeaders(output, 1, 2, 3, 4, 5, 6);
        assertEquals(6, count(output, "REPORT EXECUTION FINISHED"));
        assertTrue(output.contains("failed"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void allCityReportsHandleDatabaseFailure() {
        String output = runMenu(FailingConnection.throwingSqlException(),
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

        assertReportHeaders(output, 7, 8, 9, 10, 11, 12, 13, 14, 31, 32);
        assertEquals(10, count(output, "REPORT EXECUTION FINISHED"));
    }

    @Test
    void allCapitalCityReportsHandleDatabaseFailure() {
        String output = runMenu(FailingConnection.throwingSqlException(),
                "3",
                "1", "",
                "2", "Asia", "",
                "3", "Caribbean", "",
                "4", "5", "",
                "5", "Asia", "3", "",
                "6", "Caribbean", "3", "",
                "0", "0");

        assertReportHeaders(output, 15, 16, 17, 18, 19, 20);
        assertEquals(6, count(output, "REPORT EXECUTION FINISHED"));
    }

    @Test
    void allPopulationReportsHandleDatabaseFailure() {
        String output = runMenu(FailingConnection.throwingSqlException(),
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

        assertReportHeaders(output, 21, 22, 23, 24, 25, 26, 27, 28, 29);
        assertEquals(9, count(output, "REPORT EXECUTION FINISHED"));
        // US-25, US-27, US-28 and US-29 find no value when the database fails.
        assertTrue(count(output, "No matching population value was found.") >= 4);
        assertTrue(output.contains("Continent: Asia"));
        assertTrue(output.contains("City: Peking"));
    }

    @Test
    void languageReportHandlesDatabaseFailure() {
        String output = runMenu(FailingConnection.throwingSqlException(),
                "5", "1", "", "0", "0");

        assertReportHeaders(output, 30);
        assertEquals(1, count(output, "REPORT EXECUTION FINISHED"));
    }

    @Test
    void brokenConnectionIsShownAsDisconnected() {
        String output = runMenu(FailingConnection.throwingSqlException(), "0");

        assertTrue(output.contains("Database Status : DISCONNECTED"));
    }

    @Test
    void unexpectedErrorIsCaughtAndReportMarkedFailed() {
        String output = runMenu(FailingConnection.throwingRuntimeException(),
                "1", "1", "", "0", "0");

        assertTrue(output.contains("[ERROR] Report execution failed: Simulated unexpected error"));
        assertTrue(output.contains("REPORT EXECUTION FAILED"));
        assertTrue(output.contains("Goodbye!"));
    }
}