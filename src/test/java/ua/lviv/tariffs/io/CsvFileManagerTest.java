package ua.lviv.tariffs.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.lviv.tariffs.db.DatabaseManager;
import ua.lviv.tariffs.db.TariffDao;
import ua.lviv.tariffs.model.*;
import ua.lviv.tariffs.repository.TariffRepository;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvFileManagerTest {

    private TariffRepository repo;
    private final CsvFileManager csv = new CsvFileManager();

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        DatabaseManager dm = DatabaseManager.createInMemory();
        repo = new TariffRepository(new TariffDao(dm.getConnection()));
    }

    @Test
    void saveAndLoad_prepaid_roundTrip() throws IOException {
        repo.add(new PrepaidTariff("Eco", 49.0, 200, 300, 3.0, 100, NetworkType._4G, 10));
        String file = tempDir.resolve("test.csv").toString();
        csv.saveTariffs(repo, file);

        DatabaseManager dm2 = DatabaseManager.createInMemory();
        TariffRepository repo2 = new TariffRepository(new TariffDao(dm2.getConnection()));
        csv.loadTariffs(repo2, file);

        assertEquals(1, repo2.all().size());
        PrepaidTariff loaded = (PrepaidTariff) repo2.all().iterator().next();
        assertEquals("Eco", loaded.getName());
        assertEquals(49.0, loaded.getMonthlyFee(), 0.001);
        assertEquals(10, loaded.getTopUpBonusPercent());
    }

    @Test
    void saveAndLoad_postpaid_roundTrip() throws IOException {
        repo.add(new PostpaidTariff("Pro", 99.0, 500, 600, 10.0, 200, NetworkType._5G, 24));
        String file = tempDir.resolve("post.csv").toString();
        csv.saveTariffs(repo, file);

        DatabaseManager dm2 = DatabaseManager.createInMemory();
        TariffRepository repo2 = new TariffRepository(new TariffDao(dm2.getConnection()));
        csv.loadTariffs(repo2, file);

        PostpaidTariff loaded = (PostpaidTariff) repo2.all().iterator().next();
        assertEquals("Pro", loaded.getName());
        assertEquals(24, loaded.getContractMonths());
    }

    @Test
    void saveAndLoad_unlimited_roundTrip() throws IOException {
        repo.add(new UnlimitedTariff("Max", 149.0, 1000, 999, 0.0, 999, NetworkType._5G, 50.0, 2));
        String file = tempDir.resolve("unlim.csv").toString();
        csv.saveTariffs(repo, file);

        DatabaseManager dm2 = DatabaseManager.createInMemory();
        TariffRepository repo2 = new TariffRepository(new TariffDao(dm2.getConnection()));
        csv.loadTariffs(repo2, file);

        UnlimitedTariff loaded = (UnlimitedTariff) repo2.all().iterator().next();
        assertEquals(50.0, loaded.getFairUseGb(), 0.001);
        assertEquals(2, loaded.getThrottleMbps());
    }

    @Test
    void loadTariffs_clears_existingData() throws IOException {
        repo.add(new PrepaidTariff("Old", 10.0, 1, 1, 1.0, 1, NetworkType.GSM, 1));
        String file = tempDir.resolve("new.csv").toString();

        TariffRepository repo2 = new TariffRepository(
                new TariffDao(DatabaseManager.createInMemory().getConnection()));
        repo2.add(new PrepaidTariff("New", 20.0, 2, 2, 2.0, 2, NetworkType._3G, 2));
        csv.saveTariffs(repo2, file);

        csv.loadTariffs(repo, file);
        assertEquals(1, repo.all().size());
        assertEquals("New", repo.all().iterator().next().getName());
    }

    @Test
    void load_nonexistentFile_throwsIOException() {
        assertThrows(IOException.class,
                () -> csv.loadTariffs(repo, tempDir.resolve("ghost.csv").toString()));
    }

    @Test
    void load_invalidCsvLine_skipped() throws IOException {
        String file = tempDir.resolve("invalid.csv").toString();
        try (java.io.PrintWriter out = new java.io.PrintWriter(new java.io.FileWriter(file))) {
            out.println("type;name;monthlyFee;clients;minutes;dataGb;sms;network;extra1;extra2");
            out.println("PREPAID;BadLine;not_a_double;100;100;1.0;10;GSM;5;");
            out.println("UNKNOWN_TYPE;BadLine;50.00;100;100;1.0;10;GSM;5;");
        }
        assertDoesNotThrow(() -> csv.loadTariffs(repo, file));
        assertTrue(repo.isEmpty());
    }

    @Test
    void save_unknownTariffType_writesUnknown() throws IOException {
        Tariff custom = new Tariff("Custom", 50.0, 10, 10, 1.0, 10, NetworkType.GSM) {
            @Override
            public double effectiveFee() { return 50.0; }
        };
        repo.add(custom);
        String file = tempDir.resolve("unknown.csv").toString();
        csv.saveTariffs(repo, file);
        
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file))) {
            br.readLine(); // skip header
            String line = br.readLine();
            assertTrue(line.startsWith("UNKNOWN;Custom;"));
        }
    }
}
