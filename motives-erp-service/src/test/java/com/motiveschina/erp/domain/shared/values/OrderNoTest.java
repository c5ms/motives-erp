package com.motiveschina.erp.domain.shared.values;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class OrderNoTest {

    @Test
    void parse() {
        OrderNo no = OrderNo.parse("UNK25070100001");
        Assertions.assertEquals(LocalDate.parse("2025-07-01"), no.getDate());
        Assertions.assertEquals(1L, no.getNo());
    }

    @Test
    void testToString() {
        OrderNo no = OrderNo.of(OrderType.UNK, LocalDate.parse("2025-07-01"), 1L);
        Assertions.assertEquals("UNK25070100001", no.toString());
    }
}
