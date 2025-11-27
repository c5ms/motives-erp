package com.motiveschina.erp.framework.core.jpa;

import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JSONObjectConverterTest {

    private final JSONObjectConverter converter = new JSONObjectConverter();

    @Test
    void convertToDatabaseColumn() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.set("key1", "value1");
        jsonObject.set("key2", 123);

        String result = converter.convertToDatabaseColumn(jsonObject);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.contains("key1"));
        Assertions.assertTrue(result.contains("value1"));
    }

    @Test
    void convertToDatabaseColumnWithNull() {
        String result = converter.convertToDatabaseColumn(null);
        Assertions.assertNull(result);
    }

    @Test
    void convertToEntityAttribute() {
        String jsonStr = "{\"key1\":\"value1\",\"key2\":123}";
        JSONObject result = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("value1", result.getStr("key1"));
        Assertions.assertEquals(123, result.getInt("key2"));
    }

    @Test
    void convertToEntityAttributeWithNull() {
        JSONObject result = converter.convertToEntityAttribute(null);
        Assertions.assertNull(result);
    }

    @Test
    void convertToEntityAttributeWithEmpty() {
        JSONObject result = converter.convertToEntityAttribute("");
        Assertions.assertNull(result);
    }

    @Test
    void roundTrip() {
        JSONObject original = new JSONObject();
        original.set("name", "test");
        original.set("age", 25);

        String jsonStr = converter.convertToDatabaseColumn(original);
        JSONObject converted = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertEquals(original.getStr("name"), converted.getStr("name"));
        Assertions.assertEquals(original.getInt("age"), converted.getInt("age"));
    }
}

