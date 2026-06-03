package ua.lviv.tariffs.db;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @Test
    void getInstance_returnsSameInstance() {
        DatabaseManager m1 = DatabaseManager.getInstance();
        DatabaseManager m2 = DatabaseManager.getInstance();
        assertNotNull(m1);
        assertSame(m1, m2);
    }

    @Test
    void getConnection_returnsValidConnection() throws Exception {
        DatabaseManager manager = DatabaseManager.getInstance();
        Connection conn = manager.getConnection();
        assertNotNull(conn);
        assertFalse(conn.isClosed());
    }

    @Test
    void createInMemory_createsSeparateValidManager() throws Exception {
        DatabaseManager inMem = DatabaseManager.createInMemory();
        assertNotNull(inMem);
        Connection conn = inMem.getConnection();
        assertNotNull(conn);
        assertFalse(conn.isClosed());
        assertEquals("jdbc:sqlite::memory:", conn.getMetaData().getURL());
        inMem.close();
        assertTrue(conn.isClosed());
    }

    @Test
    void close_closesConnectionSafely() throws Exception {
        DatabaseManager inMem = DatabaseManager.createInMemory();
        Connection conn = inMem.getConnection();
        assertFalse(conn.isClosed());
        inMem.close();
        assertTrue(conn.isClosed());
        // Second call should be a no-op and safe
        assertDoesNotThrow(inMem::close);
    }
}
