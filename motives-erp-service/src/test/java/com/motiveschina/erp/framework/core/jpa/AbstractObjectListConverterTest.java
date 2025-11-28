package com.motiveschina.erp.framework.core.jpa;

import jakarta.persistence.AttributeConverter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class AbstractObjectListConverterTest {

    static class TestEntity {
        private String name;
        private Integer age;

        public TestEntity() {
        }

        public TestEntity(String name, Integer age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TestEntity that = (TestEntity) o;
            return java.util.Objects.equals(name, that.name) && java.util.Objects.equals(age, that.age);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(name, age);
        }
    }

    static class TestEntityListConverter extends AbstractObjectListConverter<TestEntity> {
    }

    private final AttributeConverter<List<TestEntity>, String> converter = new TestEntityListConverter();

    @Test
    void convertToDatabaseColumn() {
        List<TestEntity> list = Arrays.asList(
            new TestEntity("test1", 20),
            new TestEntity("test2", 30)
        );

        String result = converter.convertToDatabaseColumn(list);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.contains("test1"));
        Assertions.assertTrue(result.contains("test2"));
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
        String jsonStr = "[{\"name\":\"test1\",\"age\":20},{\"name\":\"test2\",\"age\":30}]";
        List<TestEntity> result = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("test1", result.get(0).getName());
        Assertions.assertEquals(20, result.get(0).getAge());
        Assertions.assertEquals("test2", result.get(1).getName());
        Assertions.assertEquals(30, result.get(1).getAge());
    }

    @Test
    void convertToEntityAttributeWithNull() {
        List<TestEntity> result = converter.convertToEntityAttribute(null);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void convertToEntityAttributeWithEmpty() {
        List<TestEntity> result = converter.convertToEntityAttribute("");
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void roundTrip() {
        List<TestEntity> original = Arrays.asList(
            new TestEntity("test1", 20),
            new TestEntity("test2", 30)
        );

        String jsonStr = converter.convertToDatabaseColumn(original);
        List<TestEntity> converted = converter.convertToEntityAttribute(jsonStr);

        Assertions.assertEquals(original.size(), converted.size());
        Assertions.assertEquals(original.get(0).getName(), converted.get(0).getName());
        Assertions.assertEquals(original.get(0).getAge(), converted.get(0).getAge());
        Assertions.assertEquals(original.get(1).getName(), converted.get(1).getName());
        Assertions.assertEquals(original.get(1).getAge(), converted.get(1).getAge());
    }
}

