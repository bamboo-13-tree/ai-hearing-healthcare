package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HexFormat;
import javax.sql.DataSource;

/** Read-only verification of the frozen test schema. No row values are logged. */
final class FinalOracleSnapshot {
    private static final Map<String, String> TABLES = Map.ofEntries(
            Map.entry("MEMBERS", "MEMBER_ID"), Map.entry("PRODUCTS", "PRODUCT_ID"),
            Map.entry("HEARING_AIDS", "HEARING_AID_ID"), Map.entry("HEARING_AID_SETTINGS", "SETTING_ID"),
            Map.entry("HEARING_AID_USAGE_LOGS", "USAGE_LOG_ID"), Map.entry("HEARING_AID_STATUS_LOGS", "STATUS_LOG_ID"),
            Map.entry("HEARING_TESTS", "HEARING_TEST_ID"), Map.entry("HEARING_TEST_RESULTS", "HEARING_TEST_RESULT_ID"),
            Map.entry("USER_FEEDBACKS", "FEEDBACK_ID"), Map.entry("ML_ANALYSIS_RESULTS", "ANALYSIS_ID"),
            Map.entry("RECOMMENDATIONS", "RECOMMENDATION_ID"), Map.entry("NOTICES", "NOTICE_ID"),
            Map.entry("FAQS", "FAQ_ID"), Map.entry("INQUIRIES", "INQUIRY_ID"),
            Map.entry("INQUIRY_ANSWERS", "ANSWER_ID"), Map.entry("COMPANY_INFO", "COMPANY_INFO_ID"));

    record TableState(long rows, String digest) {}

    private FinalOracleSnapshot() {}

    static void guard(Connection connection) throws Exception {
        try (var statement = connection.prepareStatement("SELECT USER, SYS_CONTEXT('USERENV','CURRENT_SCHEMA'), SYS_CONTEXT('USERENV','CON_NAME') FROM DUAL");
             var rows = statement.executeQuery()) {
            assertTrue(rows.next());
            assertEquals("HEARINGHEALTHCARE_TEST", rows.getString(1));
            assertEquals("HEARINGHEALTHCARE_TEST", rows.getString(2));
            assertEquals("FREEPDB1", rows.getString(3));
        }
    }

    static void verifyStructure(DataSource source) throws Exception {
        try (var connection = source.getConnection()) {
            guard(connection);
            assertEquals(16, count(connection, "SELECT COUNT(*) FROM USER_TABLES"));
            assertEquals(152, count(connection, "SELECT COUNT(*) FROM USER_TAB_COLUMNS"));
            assertEquals(16, count(connection, "SELECT COUNT(*) FROM USER_CONSTRAINTS WHERE CONSTRAINT_TYPE='P'"));
            assertEquals(23, count(connection, "SELECT COUNT(*) FROM USER_CONSTRAINTS WHERE CONSTRAINT_TYPE='R'"));
            assertEquals(58, count(connection, "SELECT COUNT(*) FROM USER_CONSTRAINTS WHERE CONSTRAINT_TYPE='C' AND GENERATED='USER NAME'"));
            assertEquals(6, count(connection, "SELECT COUNT(*) FROM (SELECT C.CONSTRAINT_NAME FROM USER_CONSTRAINTS C JOIN USER_CONS_COLUMNS L ON C.CONSTRAINT_NAME=L.CONSTRAINT_NAME WHERE C.CONSTRAINT_TYPE='U' GROUP BY C.CONSTRAINT_NAME HAVING COUNT(*)=1)"));
            assertEquals(1, count(connection, "SELECT COUNT(*) FROM (SELECT C.CONSTRAINT_NAME FROM USER_CONSTRAINTS C JOIN USER_CONS_COLUMNS L ON C.CONSTRAINT_NAME=L.CONSTRAINT_NAME WHERE C.CONSTRAINT_TYPE='U' GROUP BY C.CONSTRAINT_NAME HAVING COUNT(*)>1)"));
            assertEquals(119, count(connection, "SELECT COUNT(*) FROM USER_TAB_COLUMNS WHERE NULLABLE='N'"));
            assertEquals(33, count(connection, "SELECT COUNT(*) FROM USER_TAB_COLUMNS WHERE NULLABLE='Y'"));
            assertEquals(14, count(connection, "SELECT COUNT(*) FROM USER_TAB_COLUMNS WHERE DEFAULT_LENGTH>0 AND IDENTITY_COLUMN='NO'"));
            assertEquals(16, count(connection, "SELECT COUNT(*) FROM USER_TAB_IDENTITY_COLS WHERE GENERATION_TYPE='ALWAYS'"));
            assertEquals(0, count(connection, "SELECT COUNT(*) FROM USER_VIEWS"));
        }
    }

    private static long count(Connection connection, String sql) throws Exception {
        try (var statement = connection.prepareStatement(sql); var rows = statement.executeQuery()) {
            assertTrue(rows.next());
            return rows.getLong(1);
        }
    }

    static Map<String, TableState> capture(DataSource source) throws Exception {
        Map<String, TableState> snapshot = new LinkedHashMap<>();
        try (var connection = source.getConnection()) {
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            connection.setAutoCommit(false);
            try {
                guard(connection);
                for (String table : TABLES.keySet().stream().sorted().toList()) {
                    var digest = MessageDigest.getInstance("SHA-256");
                    long count = 0;
                    // Identifiers come exclusively from the fixed table/PK list above.
                    try (var statement = connection.prepareStatement("SELECT * FROM " + table + " ORDER BY " + TABLES.get(table));
                         var rows = statement.executeQuery()) {
                        var metadata = rows.getMetaData();
                        add(digest, table);
                        for (int column = 1; column <= metadata.getColumnCount(); column++) add(digest, metadata.getColumnName(column));
                        while (rows.next()) {
                            count++;
                            for (int column = 1; column <= metadata.getColumnCount(); column++) {
                                String value;
                                if (metadata.getColumnType(column) == Types.NUMERIC || metadata.getColumnType(column) == Types.DECIMAL) {
                                    var number = rows.getBigDecimal(column);
                                    value = number == null ? null : number.toPlainString();
                                } else if (metadata.getColumnType(column) == Types.TIMESTAMP || metadata.getColumnType(column) == Types.DATE) {
                                    var timestamp = rows.getTimestamp(column);
                                    value = timestamp == null ? null : timestamp.toLocalDateTime().toString();
                                } else {
                                    // Includes VARCHAR2 and CLOB without logging their contents.
                                    value = rows.getString(column);
                                }
                                add(digest, value);
                            }
                        }
                    }
                    snapshot.put(table, new TableState(count, HexFormat.of().formatHex(digest.digest())));
                }
            } finally {
                connection.rollback();
            }
        }
        return snapshot;
    }

    private static void add(MessageDigest digest, String value) {
        byte[] bytes = value == null ? null : value.getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(bytes == null ? -1 : bytes.length).array());
        if (bytes != null) digest.update(bytes);
    }

    static void assertRestored(Map<String, TableState> before, Map<String, TableState> after, String phase) {
        assertEquals(before.keySet(), after.keySet());
        for (String table : before.keySet()) {
            assertEquals(before.get(table).rows(), after.get(table).rows(), table + " row count");
            assertTrue(before.get(table).digest().equals(after.get(table).digest()), table + " data hash changed");
            System.out.printf("FINAL_RESTORE %s %s rows=%d hash=PASS%n", phase, table, after.get(table).rows());
        }
    }
}
