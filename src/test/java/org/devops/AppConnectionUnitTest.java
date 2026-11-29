package org.devops;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for connecting to and disconnecting from the database.
 * No real database is used: failures are simulated.
 */
class AppConnectionUnitTest {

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

    private static Scanner emptyInput() {
        return new Scanner(new ByteArrayInputStream(new byte[0]), StandardCharsets.UTF_8);
    }

    @Test
    void invalidDatabaseUrlFailsAfterEveryAttempt() {
        App app = new App(emptyInput());

        boolean connected = app.connect("jdbc:invalid:world", "root", "example", 3, 0);

        assertFalse(connected);
        assertNull(app.getConnection());
        assertTrue(output().contains("Connection attempt 1 failed"));
        assertTrue(output().contains("Connection attempt 2 failed"));
        assertTrue(output().contains("Connection attempt 3 failed"));
        assertFalse(output().contains("Connection attempt 4 failed"));
        assertFalse(output().contains("Successfully connected"));
    }

    @Test
    void zeroAttemptsDoesNotTryToConnect() {
        App app = new App(emptyInput());

        assertFalse(app.connect("jdbc:invalid:world", "root", "example", 0, 0));
        assertFalse(output().contains("Connection attempt"));
    }

    @Test
    void disconnectWithoutConnectionDoesNothing() {
        App app = new App(emptyInput());

        assertDoesNotThrow(app::disconnect);
        assertFalse(output().contains("Disconnected from database."));
    }

    @Test
    void errorWhileClosingConnectionIsReported() {
        App app = new App(emptyInput(), FailingConnection.throwingSqlException());

        assertDoesNotThrow(app::disconnect);
        assertTrue(output().contains("[ERROR] Error closing database connection"));
    }

    @Test
    void injectedConnectionIsReturned() {
        App app = new App(emptyInput(), FailingConnection.throwingSqlException());

        assertNotNull(app.getConnection());
    }
}