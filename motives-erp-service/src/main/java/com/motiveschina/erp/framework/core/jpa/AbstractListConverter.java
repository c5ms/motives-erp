package com.motiveschina.erp.framework.core.jpa;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

public abstract class AbstractListConverter<Element> implements AttributeConverter<List<Element>, String> {

    protected static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private volatile Class<Element> elementClass;

    @SuppressWarnings("unchecked")
    protected Class<Element> getElementClass() {
        if (elementClass == null) {
            synchronized (this) {
                if (elementClass == null) {
                    Type genericSuperclass = this.getClass().getGenericSuperclass();
                    if (genericSuperclass instanceof ParameterizedType parameterizedType) {
                        Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
                        if (actualTypeArguments.length > 0 && actualTypeArguments[0] instanceof Class) {
                            elementClass = (Class<Element>) actualTypeArguments[0];
                        } else {
                            throw new IllegalStateException("Cannot determine element class from generic type");
                        }
                    } else {
                        throw new IllegalStateException("Cannot determine element class from generic type");
                    }
                }
            }
        }
        return elementClass;
    }

    @Override
    public String convertToDatabaseColumn(List<Element> attribute) {
        try {
            if (attribute == null || attribute.isEmpty()) {
                return "[]";
            }
            return OBJECT_MAPPER.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting list to JSON", e);
        }
    }

    @Override
    public List<Element> convertToEntityAttribute(String dbData) {
        try {
            if (dbData == null || dbData.trim().isEmpty()) {
                return Collections.emptyList();
            }
            var javaType = OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, getElementClass());
            return OBJECT_MAPPER.readValue(dbData, javaType);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting JSON to list", e);
        }
    }
}


