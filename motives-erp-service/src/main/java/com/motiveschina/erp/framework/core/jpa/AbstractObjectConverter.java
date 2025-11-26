package com.motiveschina.erp.framework.core.jpa;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public abstract class AbstractObjectConverter<Entity> implements AttributeConverter<Entity, String> {

    protected static final ObjectMapper objectMapper = new ObjectMapper();

    private volatile Class<Entity> entityClass;

    @SuppressWarnings("unchecked")
    protected Class<Entity> getEntityClass() {
        if (entityClass == null) {
            synchronized (this) {
                if (entityClass == null) {
                    Type genericSuperclass = this.getClass().getGenericSuperclass();
                    if (genericSuperclass instanceof ParameterizedType parameterizedType) {
                        Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
                        if (actualTypeArguments.length > 0 && actualTypeArguments[0] instanceof Class) {
                            entityClass = (Class<Entity>) actualTypeArguments[0];
                        } else {
                            throw new IllegalStateException("Cannot determine entity class from generic type");
                        }
                    } else {
                        throw new IllegalStateException("Cannot determine entity class from generic type");
                    }
                }
            }
        }
        return entityClass;
    }

    @Override
    public String convertToDatabaseColumn(Entity attribute) {
        try {
            if (attribute == null) {
                return null;
            }
            return objectMapper.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting entity to database column", e);
        }
    }

    @Override
    public Entity convertToEntityAttribute(String dbData) {
        try {
            if (dbData == null || dbData.trim().isEmpty()) {
                return null;
            }
            return objectMapper.readValue(dbData, getEntityClass());
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting database column to entity", e);
        }
    }
}
