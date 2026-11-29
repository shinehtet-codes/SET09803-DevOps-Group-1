package org.devops;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the remaining decisions in App: numbers outside the menu
 * range, input that ends at different points, a closed connection, and an
 * interrupted connection retry. No real database is used.
 */
class AppBranchUnitTest {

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

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    private static Scanner input(String text) {
        return new Scanner(
                new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
    }

    /** A connection that reports itself as already closed. */
    private static Connection closedConnection() {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "isClosed":
                            return true;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });
    }

    // ----- Menu ranges -----

    @Test
    void negativeCategoryIsRejected() {
        new App(input("-1\n0\n")).runMenu();

        assertTrue(output().contains("Invalid category. Please select a number from 0 to 5."));
    }

    @Test
    void negativeReportSelectionIsRejected() {
        new App(input("1\n-1\n0\n0\n")).runMenu();

        assertTrue(output().contains("Invalid report selection. Choose a listed option."));
    }

    // ----- Input ending at different points -----

    @Test
    void inputEndingInCategoryMenuStopsCleanly() {
        assertDoesNotThrow(() -> new App(input("1\n")).runMenu());
        assertFalse(output().contains("Goodbye!"));
    }

    @Test
    void inputEndingWhileAskingForNStopsCleanly() {
        // Category 1, report 4 (Top N countries), then input ends at the N prompt.
        assertDoesNotThrow(() -> new App(input("1\n4\n")).runMenu());
        assertFalse(output().contains("REPORT EXECUTION FINISHED"));
    }

    @Test
    void inputEndingAfterAReportStopsCleanly() {
        // Report runs, then input ends instead of ENTER.
        assertDoesNotThrow(() ->
                new App(input("1\n1\n"), FailingConnection.throwingSqlException()).runMenu());
        assertTrue(output().contains("REPORT EXECUTION FINISHED"));
        assertFalse(output().contains("Goodbye!"));
    }

    // ----- Connection state -----

    @Test
    void closedConnectionIsShownAsDisconnected() {
        new App(input("0\n"), closedConnection()).runMenu();

        assertTrue(output().contains("Database Status : DISCONNECTED"));
    }

    @Test
    void interruptedRetryStopsConnecting() {
        App app = new App(input(""));

        Thread.currentThread().interrupt();
        try {
            assertFalse(app.connect("jdbc:invalid:world", "root", "example", 3, 1000));
        } finally {
            // Clear the interrupt flag so other tests are not affected.
            Thread.interrupted();
        }

        assertTrue(output().contains("Connection attempt 1 failed"));
        assertFalse(output().contains("Connection attempt 2 failed"));
    }

    @Test
    void defaultConstructorReadsFromStandardInput() {
        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8)));
            App app = new App();
            app.runMenu();
        } finally {
            System.setIn(originalIn);
        }

        assertTrue(output().contains("Goodbye!"));
    }
}