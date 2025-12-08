package com.motiveschina.erp.framework.core.jpa;

import cn.hutool.core.util.TypeUtil;
import cn.hutool.json.JSONUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public abstract class AbstractObjectConverter<Entity> implements AttributeConverter<Entity, String> {

    @SuppressWarnings("unchecked")
    private Class<Entity> getCLass() {
        return (Class<Entity>) TypeUtil.getClass(TypeUtil.getTypeArgument(this.getClass(), 0));
    }

    @Override
    public String convertToDatabaseColumn(Entity attribute) {
        try {
            if (attribute == null) {
                return null;
            }
            return JSONUtil.toJsonStr(attribute);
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
            return JSONUtil.toBean(dbData, getCLass());
        } catch (Exception e) {
            throw new IllegalArgumentException("Error converting database column to entity", e);
        }
    }
}
