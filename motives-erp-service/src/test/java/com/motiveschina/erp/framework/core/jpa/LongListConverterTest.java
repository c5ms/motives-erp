package com.motiveschina.erp.framework.core.jpa;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class LongListConverterTest {

    private final LongListConverter converter = new LongListConverter();

    @Test
    void convertToDatabaseColumn() {
        List<Long> list = Arrays.asList(1L, 2L, 3L);
        String result = converter.convertToDatabaseColumn(list);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.contains("1"));
        Assertions.assertTrue(result.contains("2"));
        Assertions.assertTrue(result.contains("3"));
    }

    @Test
    void convertToDatabaseColumnWithNull() {
        String result = converter.convertToDatabaseColumn(null);
        Assertions.assertEquals("[]", result);
    }

    @Test
    void convertToDatabaseColumnWithEmpty() {
        String result = converter.convertToDatabaseColumn(new ArrayList<>());
        Assertions.assertEquals("[]", result);
    }

    @Test
    void convertToEntityAttribute() {
        String jsonStr = "[1,2,3]";
        List<Long> result = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(3, result.size());
        Assertions.assertEquals(1L, result.get(0));
        Assertions.assertEquals(2L, result.get(1));
        Assertions.assertEquals(3L, result.get(2));
    }

    @Test
    void convertToEntityAttributeWithNull() {
        List<Long> result = converter.convertToEntityAttribute(null);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void convertToEntityAttributeWithEmpty() {
        List<Long> result = converter.convertToEntityAttribute("");
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void roundTrip() {
        List<Long> original = Arrays.asList(10L, 20L, 30L);

        String jsonStr = converter.convertToDatabaseColumn(original);
        List<Long> converted = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertEquals(original, converted);
    }
}

