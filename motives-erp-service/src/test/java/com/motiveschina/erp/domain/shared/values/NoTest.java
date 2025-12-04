package com.motiveschina.erp.domain.shared.values;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class NoTest {

    @Test
    void parse() {
        No no = No.parse("UNK25070100001");
        Assertions.assertEquals(LocalDate.parse("2025-07-01"), no.getDate());
        Assertions.assertEquals(1L, no.getNo());

        no = No.parse("UNK25070100001-1");
        Assertions.assertEquals(1L, no.getSub());
        Assertions.assertEquals(LocalDate.parse("2025-07-01"), no.getDate());
    }

    @Test
    void testToString() {
        No no = No.of(NoType.UNK, LocalDate.parse("2025-07-01"), 1L);
        Assertions.assertEquals("UNK25070100001", no.toString());

        no = no.withSub(1);
        Assertions.assertEquals("UNK25070100001-1", no.toString());
        Assertions.assertEquals(1L, no.getSub());
    }
}
