package ua.lviv.tariffs.db;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lviv.tariffs.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TariffDaoTest {

    private TariffDao dao;

    @BeforeEach
    void setUp() {
        DatabaseManager dm = DatabaseManager.createInMemory();
        dao = new TariffDao(dm.getConnection());
    }

    private PrepaidTariff prepaid(String name) {
        return new PrepaidTariff(name, 50.0, 100, 200, 5.0, 50, NetworkType._4G, 10);
    }

    @Test
    void insert_and_findAll_roundTrip() throws SQLException {
        dao.insert(prepaid("Alpha"));
        List<Tariff> all = dao.findAll();
        assertEquals(1, all.size());
        assertEquals("Alpha", all.get(0).getName());
    }

    @Test
    void insert_prepaid_preservesBonus() throws SQLException {
        dao.insert(new PrepaidTariff("P", 50.0, 10, 100, 1.0, 5, NetworkType.GSM, 15));
        PrepaidTariff result = (PrepaidTariff) dao.findAll().get(0);
        assertEquals(15, result.getTopUpBonusPercent());
    }

    @Test
    void insert_postpaid_preservesContractMonths() throws SQLException {
        dao.insert(new PostpaidTariff("C", 80.0, 50, 300, 10.0, 100, NetworkType._4G, 24));
        PostpaidTariff result = (PostpaidTariff) dao.findAll().get(0);
        assertEquals(24, result.getContractMonths());
    }

    @Test
    void insert_unlimited_preservesExtraFields() throws SQLException {
        dao.insert(new UnlimitedTariff("U", 120.0, 200, 500, 0.0, 200, NetworkType._5G, 40.0, 2));
        UnlimitedTariff result = (UnlimitedTariff) dao.findAll().get(0);
        assertEquals(40.0, result.getFairUseGb(), 0.001);
        assertEquals(2, result.getThrottleMbps());
    }

    @Test
    void delete_removesEntry() throws SQLException {
        PrepaidTariff t = prepaid("ToDelete");
        dao.insert(t);
        dao.delete(t.getId());
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void update_changesValues() throws SQLException {
        PrepaidTariff t = prepaid("OldName");
        dao.insert(t);
        t.setName("NewName");
        t.setMonthlyFee(99.0);
        dao.update(t);
        Tariff loaded = dao.findAll().get(0);
        assertEquals("NewName", loaded.getName());
        assertEquals(99.0, loaded.getMonthlyFee(), 0.001);
    }

    @Test
    void deleteAll_clearsTable() throws SQLException {
        dao.insert(prepaid("A"));
        dao.insert(prepaid("B"));
        dao.deleteAll();
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAll_preservesUuid() throws SQLException {
        PrepaidTariff t = prepaid("UuidTest");
        dao.insert(t);
        UUID saved = t.getId();
        UUID loaded = dao.findAll().get(0).getId();
        assertEquals(saved, loaded);
    }

    @Test
    void findAll_multipleTypes_returnsAll() throws SQLException {
        dao.insert(new PrepaidTariff("P", 50.0, 10, 100, 1.0, 5, NetworkType.GSM, 5));
        dao.insert(new PostpaidTariff("C", 80.0, 20, 200, 2.0, 10, NetworkType._4G, 12));
        dao.insert(new UnlimitedTariff("U", 100.0, 30, 300, 0.0, 15, NetworkType._5G, 20.0, 1));
        assertEquals(3, dao.findAll().size());
    }
}
