package ua.lviv.tariffs.util;

import org.junit.jupiter.api.Test;
import ua.lviv.tariffs.model.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FeeComparatorTest {

    private PrepaidTariff tariff(double fee) {
        return new PrepaidTariff("T", fee, 0, 0, 0.0, 0, NetworkType.GSM, 0);
    }

    @Test
    void compare_lowerFeeFirst() {
        FeeComparator cmp = new FeeComparator();
        assertTrue(cmp.compare(tariff(10.0), tariff(20.0)) < 0);
    }

    @Test
    void compare_higherFeeSecond() {
        FeeComparator cmp = new FeeComparator();
        assertTrue(cmp.compare(tariff(99.0), tariff(50.0)) > 0);
    }

    @Test
    void compare_equalFees_returnsZero() {
        FeeComparator cmp = new FeeComparator();
        assertEquals(0, cmp.compare(tariff(50.0), tariff(50.0)));
    }

    @Test
    void sort_ordersByFeeAscending() {
        List<Tariff> list = Arrays.asList(tariff(30.0), tariff(10.0), tariff(20.0));
        list.sort(new FeeComparator());
        assertEquals(10.0, list.get(0).getMonthlyFee(), 0.001);
        assertEquals(20.0, list.get(1).getMonthlyFee(), 0.001);
        assertEquals(30.0, list.get(2).getMonthlyFee(), 0.001);
    }
}
