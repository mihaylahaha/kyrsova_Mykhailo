package ua.lviv.tariffs.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lviv.tariffs.db.DatabaseManager;
import ua.lviv.tariffs.db.TariffDao;
import ua.lviv.tariffs.model.*;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TariffRepositoryTest {

    private TariffRepository repo;

    @BeforeEach
    void setUp() {
        DatabaseManager dm = DatabaseManager.createInMemory();
        repo = new TariffRepository(new TariffDao(dm.getConnection()));
    }

    private PrepaidTariff prepaid(String name) {
        return new PrepaidTariff(name, 50.0, 100, 200, 5.0, 50, NetworkType._4G, 10);
    }

    @Test
    void add_increasesSize() {
        assertTrue(repo.isEmpty());
        repo.add(prepaid("A"));
        assertEquals(1, repo.size());
        assertFalse(repo.isEmpty());
    }

    @Test
    void findById_returnsCorrectTariff() {
        PrepaidTariff t = prepaid("FindMe");
        repo.add(t);
        Tariff found = repo.findById(t.getId());
        assertNotNull(found);
        assertEquals("FindMe", found.getName());
    }

    @Test
    void findById_unknownId_returnsNull() {
        assertNull(repo.findById(UUID.randomUUID()));
    }

    @Test
    void remove_decreasesSize() {
        PrepaidTariff t = prepaid("Del");
        repo.add(t);
        repo.remove(t.getId());
        assertTrue(repo.isEmpty());
        assertNull(repo.findById(t.getId()));
    }

    @Test
    void update_modifiesName() {
        PrepaidTariff t = prepaid("OldName");
        repo.add(t);
        t.setName("NewName");
        repo.update(t);
        assertEquals("NewName", repo.findById(t.getId()).getName());
    }

    @Test
    void clear_emptiesRepo() {
        repo.add(prepaid("A"));
        repo.add(prepaid("B"));
        repo.clear();
        assertTrue(repo.isEmpty());
        assertEquals(0, repo.size());
    }

    @Test
    void all_returnsAllAddedTariffs() {
        repo.add(prepaid("X"));
        repo.add(prepaid("Y"));
        assertEquals(2, repo.all().size());
    }

    @Test
    void all_isUnmodifiable() {
        repo.add(prepaid("A"));
        assertThrows(UnsupportedOperationException.class,
                () -> repo.all().clear());
    }

    @Test
    void loadFromDb_withExistingData_populatesStore() throws java.sql.SQLException {
        // Persist a tariff via the real DAO first
        DatabaseManager dm = DatabaseManager.createInMemory();
        TariffDao realDao = new TariffDao(dm.getConnection());
        PrepaidTariff t = prepaid("Preloaded");
        realDao.insert(t);

        // Create a new repository backed by the same connection — loadFromDb fires in constructor
        TariffRepository r = new TariffRepository(new TariffDao(dm.getConnection()));
        assertEquals(1, r.size());
        assertEquals("Preloaded", r.findById(t.getId()).getName());
    }

    @Test
    void loadFromDb_throwsSQLException_handlesException() {
        TariffDao stubDao = new TariffDao(null) {
            @Override
            public java.util.List<Tariff> findAll() throws java.sql.SQLException {
                throw new java.sql.SQLException("DB Error");
            }
        };
        assertDoesNotThrow(() -> new TariffRepository(stubDao));
    }

    @Test
    void add_throwsSQLException_handlesException() throws java.sql.SQLException {
        DatabaseManager dm = DatabaseManager.createInMemory();
        TariffDao realDao = new TariffDao(dm.getConnection());
        TariffDao stubDao = new TariffDao(null) {
            @Override
            public java.util.List<Tariff> findAll() throws java.sql.SQLException {
                return realDao.findAll();
            }

            @Override
            public void insert(Tariff t) throws java.sql.SQLException {
                throw new java.sql.SQLException("DB Error");
            }
        };
        TariffRepository r = new TariffRepository(stubDao);
        PrepaidTariff t = prepaid("A");
        assertDoesNotThrow(() -> r.add(t));
    }

    @Test
    void remove_throwsSQLException_handlesException() throws java.sql.SQLException {
        DatabaseManager dm = DatabaseManager.createInMemory();
        TariffDao realDao = new TariffDao(dm.getConnection());
        TariffDao stubDao = new TariffDao(null) {
            @Override
            public java.util.List<Tariff> findAll() throws java.sql.SQLException {
                return realDao.findAll();
            }

            @Override
            public void insert(Tariff t) throws java.sql.SQLException {
                realDao.insert(t);
            }

            @Override
            public void delete(UUID id) throws java.sql.SQLException {
                throw new java.sql.SQLException("DB Error");
            }
        };
        TariffRepository r = new TariffRepository(stubDao);
        PrepaidTariff t = prepaid("A");
        r.add(t);
        assertDoesNotThrow(() -> r.remove(t.getId()));
    }

    @Test
    void update_throwsSQLException_handlesException() throws java.sql.SQLException {
        DatabaseManager dm = DatabaseManager.createInMemory();
        TariffDao realDao = new TariffDao(dm.getConnection());
        TariffDao stubDao = new TariffDao(null) {
            @Override
            public java.util.List<Tariff> findAll() throws java.sql.SQLException {
                return realDao.findAll();
            }

            @Override
            public void insert(Tariff t) throws java.sql.SQLException {
                realDao.insert(t);
            }

            @Override
            public void update(Tariff t) throws java.sql.SQLException {
                throw new java.sql.SQLException("DB Error");
            }
        };
        TariffRepository r = new TariffRepository(stubDao);
        PrepaidTariff t = prepaid("A");
        r.add(t);
        assertDoesNotThrow(() -> r.update(t));
    }

    @Test
    void clear_throwsSQLException_handlesException() throws java.sql.SQLException {
        DatabaseManager dm = DatabaseManager.createInMemory();
        TariffDao realDao = new TariffDao(dm.getConnection());
        TariffDao stubDao = new TariffDao(null) {
            @Override
            public java.util.List<Tariff> findAll() throws java.sql.SQLException {
                return realDao.findAll();
            }

            @Override
            public void deleteAll() throws java.sql.SQLException {
                throw new java.sql.SQLException("DB Error");
            }
        };
        TariffRepository r = new TariffRepository(stubDao);
        assertDoesNotThrow(() -> r.clear());
    }
}
