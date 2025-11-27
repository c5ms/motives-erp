package com.motiveschina.erp.framework.core.jpa;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

class StringMapConverterTest {

    private final StringMapConverter converter = new StringMapConverter();

    @Test
    void convertToDatabaseColumn() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");

        String result = converter.convertToDatabaseColumn(map);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.contains("key1"));
        Assertions.assertTrue(result.contains("value1"));
        Assertions.assertTrue(result.contains("key2"));
        Assertions.assertTrue(result.contains("value2"));
    }

    @Test
    void convertToDatabaseColumnWithNull() {
        String result = converter.convertToDatabaseColumn(null);
        Assertions.assertEquals("{}", result);
    }

    @Test
    void convertToDatabaseColumnWithEmpty() {
        String result = converter.convertToDatabaseColumn(new HashMap<>());
        Assertions.assertEquals("{}", result);
    }

    @Test
    void convertToEntityAttribute() {
        String jsonStr = "{\"key1\":\"value1\",\"key2\":\"value2\"}";
        Map<String, String> result = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("value1", result.get("key1"));
        Assertions.assertEquals("value2", result.get("key2"));
    }

    @Test
    void convertToEntityAttributeWithNull() {
        Map<String, String> result = converter.convertToEntityAttribute(null);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void convertToEntityAttributeWithEmpty() {
        Map<String, String> result = converter.convertToEntityAttribute("");
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void convertToEntityAttributeWithNumberValue() {
        String jsonStr = "{\"key1\":\"value1\",\"key2\":123}";
        Map<String, String> result = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("value1", result.get("key1"));
        Assertions.assertEquals("123", result.get("key2"));
    }

    @Test
    void roundTrip() {
        Map<String, String> original = new HashMap<>();
        original.put("name", "test");
        original.put("age", "25");

        String jsonStr = converter.convertToDatabaseColumn(original);
        Map<String, String> converted = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertEquals(original, converted);
    }
}

