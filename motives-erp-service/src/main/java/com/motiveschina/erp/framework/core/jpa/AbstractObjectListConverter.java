package com.motiveschina.erp.framework.core.jpa;

import cn.hutool.core.util.TypeUtil;
import cn.hutool.json.JSONUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;

@Converter
public abstract class AbstractObjectListConverter<Entity> implements AttributeConverter<List<Entity>, String> {

    @SuppressWarnings("unchecked")
    private Class<Entity> getEntityClass() {
        return (Class<Entity>) TypeUtil.getClass(TypeUtil.getTypeArgument(this.getClass(), 0));
    }

    @Override
    public String convertToDatabaseColumn(List<Entity> attribute) {
        try {
            if (attribute == null || attribute.isEmpty()) {
                return "[]";
            }
            return JSONUtil.toJsonStr(attribute);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting entity list to database column", e);
        }
    }

    @Override
    public List<Entity> convertToEntityAttribute(String dbData) {
        try {
            if (dbData == null || dbData.trim().isEmpty()) {
                return new ArrayList<>();
            }
            return JSONUtil.toList(dbData, getEntityClass());
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting database column to entity list", e);
        }
    }
}
