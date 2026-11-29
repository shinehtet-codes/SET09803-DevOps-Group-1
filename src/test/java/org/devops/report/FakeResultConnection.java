package org.devops.report;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Test helper: a fake database connection that returns fixed rows.
 *
 * Unit tests use it to check how report methods turn rows into objects
 * (for example a country with no capital) without a real database.
 * Every query on the connection returns the same rows.
 */
final class FakeResultConnection {

    private FakeResultConnection() {
        // Helper class - no instances.
    }

    /**
     * Creates a connection whose queries return the given rows.
     * Each row maps a column name to its value; a missing column reads as NULL.
     */
    @SafeVarargs
    static Connection withRows(Map<String, Object>... rows) {
        List<Map<String, Object>> data = Arrays.asList(rows);

        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "prepareStatement":
                            return statement(PreparedStatement.class, data);
                        case "createStatement":
                            return statement(Statement.class, data);
                        case "isClosed":
                            return false;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "FakeResultConnection";
                        default:
                            return null;
                    }
                });
    }

    /** A connection whose queries return no rows at all. */
    static Connection empty() {
        return withRows();
    }

    private static Object statement(Class<?> type, List<Map<String, Object>> data) {
        return Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (proxy, method, args) -> {
                    if (method.getName().equals("executeQuery")) {
                        return resultSet(data);
                    }
                    return null;
                });
    }

    private static ResultSet resultSet(List<Map<String, Object>> data) {
        int[] index = {-1};
        boolean[] lastWasNull = {false};

        return (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "next":
                            index[0]++;
                            return index[0] < data.size();
                        case "getString": {
                            Object value = column(data, index[0], args[0]);
                            lastWasNull[0] = value == null;
                            return value == null ? null : value.toString();
                        }
                        case "getLong": {
                            Object value = column(data, index[0], args[0]);
                            lastWasNull[0] = value == null;
                            return value == null ? 0L : ((Number) value).longValue();
                        }
                        case "getDouble": {
                            Object value = column(data, index[0], args[0]);
                            lastWasNull[0] = value == null;
                            return value == null ? 0.0 : ((Number) value).doubleValue();
                        }
                        case "wasNull":
                            return lastWasNull[0];
                        default:
                            return null;
                    }
                });
    }

    /** Columns can be read by name or by position (1 = first value in the row). */
    private static Object column(List<Map<String, Object>> data, int row, Object key) {
        Map<String, Object> values = data.get(row);
        if (key instanceof Integer position) {
            return values.values().toArray()[position - 1];
        }
        return values.get(key);
    }
}