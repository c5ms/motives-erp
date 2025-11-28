package com.motiveschina.erp.framework.core.jpa;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class StringListConverterTest {

    private final StringListConverter converter = new StringListConverter();

    @Test
    void convertToDatabaseColumn() {
        List<String> list = Arrays.asList("a", "b", "c");
        String result = converter.convertToDatabaseColumn(list);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.contains("a"));
        Assertions.assertTrue(result.contains("b"));
        Assertions.assertTrue(result.contains("c"));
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
        String jsonStr = "[\"a\",\"b\",\"c\"]";
        List<String> result = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(3, result.size());
        Assertions.assertEquals("a", result.get(0));
        Assertions.assertEquals("b", result.get(1));
        Assertions.assertEquals("c", result.get(2));
    }

    @Test
    void convertToEntityAttributeWithNull() {
        List<String> result = converter.convertToEntityAttribute(null);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void convertToEntityAttributeWithEmpty() {
        List<String> result = converter.convertToEntityAttribute("");
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void roundTrip() {
        List<String> original = Arrays.asList("test1", "test2", "test3");

        String jsonStr = converter.convertToDatabaseColumn(original);
        List<String> converted = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertEquals(original, converted);
    }
}

