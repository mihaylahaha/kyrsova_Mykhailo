package ua.lviv.tariffs.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TariffModelTest {

    // --- PrepaidTariff ---

    @Test
    void prepaid_getters_returnCorrectValues() {
        PrepaidTariff t = new PrepaidTariff("Basic", 50.0, 100, 200, 5.0, 50, NetworkType._4G, 10);
        assertEquals("Basic", t.getName());
        assertEquals(50.0, t.getMonthlyFee());
        assertEquals(100, t.getClients());
        assertEquals(200, t.getMinutes());
        assertEquals(5.0, t.getDataGb());
        assertEquals(50, t.getSms());
        assertEquals(NetworkType._4G, t.getNetwork());
        assertEquals(10, t.getTopUpBonusPercent());
        assertNotNull(t.getId());
    }

    @Test
    void prepaid_effectiveFee_calculatedCorrectly() {
        PrepaidTariff t = new PrepaidTariff("X", 100.0, 0, 0, 0, 0, NetworkType.GSM, 20);
        assertEquals(80.0, t.effectiveFee(), 0.001);
    }

    @Test
    void prepaid_setters_updateValues() {
        PrepaidTariff t = new PrepaidTariff("X", 10.0, 1, 1, 1.0, 1, NetworkType.GSM, 5);
        t.setName("Y");
        t.setMonthlyFee(99.0);
        t.setClients(999);
        t.setMinutes(500);
        t.setDataGb(20.0);
        t.setSms(100);
        t.setNetwork(NetworkType._5G);
        t.setTopUpBonusPercent(15);
        assertEquals("Y", t.getName());
        assertEquals(99.0, t.getMonthlyFee());
        assertEquals(999, t.getClients());
        assertEquals(500, t.getMinutes());
        assertEquals(20.0, t.getDataGb());
        assertEquals(100, t.getSms());
        assertEquals(NetworkType._5G, t.getNetwork());
        assertEquals(15, t.getTopUpBonusPercent());
    }

    @Test
    void prepaid_uuidConstructor_preservesId() {
        UUID id = UUID.randomUUID();
        PrepaidTariff t = new PrepaidTariff(id, "P", 10.0, 0, 0, 0.0, 0, NetworkType.GSM, 5);
        assertEquals(id, t.getId());
    }

    @Test
    void prepaid_toString_containsBonus() {
        PrepaidTariff t = new PrepaidTariff("P", 10.0, 0, 0, 0.0, 0, NetworkType.GSM, 7);
        assertTrue(t.toString().contains("7"));
    }

    // --- PostpaidTariff ---

    @Test
    void postpaid_effectiveFee_calculatedCorrectly() {
        PostpaidTariff t = new PostpaidTariff("C", 120.0, 0, 0, 0, 0, NetworkType.GSM, 12);
        assertEquals(120.0, t.effectiveFee(), 0.001);
    }

    @Test
    void postpaid_effectiveFee_zeroMonths_returnsMonthlyFee() {
        PostpaidTariff t = new PostpaidTariff("C", 80.0, 0, 0, 0, 0, NetworkType.GSM, 0);
        assertEquals(80.0, t.effectiveFee(), 0.001);
    }

    @Test
    void postpaid_setContractMonths_updates() {
        PostpaidTariff t = new PostpaidTariff("C", 80.0, 0, 0, 0, 0, NetworkType.GSM, 6);
        t.setContractMonths(24);
        assertEquals(24, t.getContractMonths());
    }

    @Test
    void postpaid_uuidConstructor_preservesId() {
        UUID id = UUID.randomUUID();
        PostpaidTariff t = new PostpaidTariff(id, "C", 10.0, 0, 0, 0.0, 0, NetworkType.GSM, 12);
        assertEquals(id, t.getId());
    }

    @Test
    void postpaid_toString_containsContractMonths() {
        PostpaidTariff t = new PostpaidTariff("C", 10.0, 0, 0, 0, 0, NetworkType.GSM, 24);
        assertTrue(t.toString().contains("24"));
    }

    // --- UnlimitedTariff ---

    @Test
    void unlimited_effectiveFee_calculatedCorrectly() {
        UnlimitedTariff t = new UnlimitedTariff("U", 100.0, 0, 0, 0, 0, NetworkType._4G, 50.0, 1);
        assertEquals(2.0, t.effectiveFee(), 0.001);
    }

    @Test
    void unlimited_effectiveFee_zeroFairUse_returnsMonthlyFee() {
        UnlimitedTariff t = new UnlimitedTariff("U", 100.0, 0, 0, 0, 0, NetworkType._4G, 0.0, 1);
        assertEquals(100.0, t.effectiveFee(), 0.001);
    }

    @Test
    void unlimited_setters_updateValues() {
        UnlimitedTariff t = new UnlimitedTariff("U", 100.0, 0, 0, 0, 0, NetworkType._4G, 50.0, 1);
        t.setFairUseGb(100.0);
        t.setThrottleMbps(2);
        assertEquals(100.0, t.getFairUseGb());
        assertEquals(2, t.getThrottleMbps());
    }

    @Test
    void unlimited_uuidConstructor_preservesId() {
        UUID id = UUID.randomUUID();
        UnlimitedTariff t = new UnlimitedTariff(id, "U", 10.0, 0, 0, 0.0, 0, NetworkType.GSM, 10.0, 1);
        assertEquals(id, t.getId());
    }

    @Test
    void unlimited_toString_containsFairUse() {
        UnlimitedTariff t = new UnlimitedTariff("U", 10.0, 0, 0, 0, 0, NetworkType.GSM, 33.0, 5);
        assertTrue(t.toString().contains("33.0"));
    }

    // --- NetworkType ---

    @Test
    void networkType_allValues_exist() {
        assertNotNull(NetworkType.GSM);
        assertNotNull(NetworkType._3G);
        assertNotNull(NetworkType._4G);
        assertNotNull(NetworkType._5G);
    }
}
