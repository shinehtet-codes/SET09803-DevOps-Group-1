package org.devops;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Test helper that creates fake database connections which always fail.
 *
 * It lets unit tests reach the error-handling code (catch blocks) in the
 * report classes and in App without needing a real MySQL database.
 */
public final class FailingConnection {

    private FailingConnection() {
        // Helper class - no instances.
    }

    /**
     * A connection where every database call throws SQLException,
     * like a database that has gone down.
     */
    public static Connection throwingSqlException() {
        return create(new SQLException("Simulated database failure"), false);
    }

    /**
     * A connection where every database call throws an unexpected
     * RuntimeException, to test the application's last-resort error handling.
     * The connection reports itself as open, so the menu still starts and
     * the error happens when a report runs.
     */
    public static Connection throwingRuntimeException() {
        return create(new IllegalStateException("Simulated unexpected error"), true);
    }

    private static Connection create(Exception failure, boolean looksOpen) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            return "FailingConnection";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "isClosed":
                            if (looksOpen) {
                                return false;
                            }
                            throw failure;
                        default:
                            throw failure;
                    }
                }
        );
    }
}