package ua.lviv.tariffs.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lviv.tariffs.db.DatabaseManager;
import ua.lviv.tariffs.db.TariffDao;
import ua.lviv.tariffs.model.*;
import ua.lviv.tariffs.repository.TariffRepository;

import static org.junit.jupiter.api.Assertions.*;

class TariffAnalyticsTest {

    private TariffRepository repo;
    private TariffAnalytics analytics;

    @BeforeEach
    void setUp() {
        DatabaseManager dm = DatabaseManager.createInMemory();
        repo = new TariffRepository(new TariffDao(dm.getConnection()));
        analytics = new TariffAnalytics();
    }

    @Test
    void totalClients_emptyRepo_returnsZero() {
        assertEquals(0, analytics.totalClients(repo));
    }

    @Test
    void totalClients_multipleEntries_sumsCorrectly() {
        repo.add(new PrepaidTariff("A", 50.0, 100, 100, 1.0, 10, NetworkType.GSM, 5));
        repo.add(new PostpaidTariff("B", 80.0, 200, 200, 2.0, 20, NetworkType._4G, 12));
        assertEquals(300, analytics.totalClients(repo));
    }

    @Test
    void averageMonthlyFee_emptyRepo_returnsZero() {
        assertEquals(0.0, analytics.averageMonthlyFee(repo), 0.001);
    }

    @Test
    void averageMonthlyFee_multipleEntries_calculatesCorrectly() {
        repo.add(new PrepaidTariff("A", 60.0, 10, 100, 1.0, 10, NetworkType.GSM, 5));
        repo.add(new PrepaidTariff("B", 100.0, 10, 100, 1.0, 10, NetworkType.GSM, 5));
        assertEquals(80.0, analytics.averageMonthlyFee(repo), 0.001);
    }

    @Test
    void averageMonthlyFee_singleEntry_returnsItsFee() {
        repo.add(new UnlimitedTariff("U", 99.0, 10, 300, 5.0, 50, NetworkType._5G, 30.0, 1));
        assertEquals(99.0, analytics.averageMonthlyFee(repo), 0.001);
    }
}
