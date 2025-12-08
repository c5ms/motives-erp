package com.motiveschina.erp.domain.shared.no;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NoJpaConverter implements AttributeConverter<No, String> {

    @Override
    public String convertToDatabaseColumn(No attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.toString();
    }

    @Override
    public No convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return No.parse(dbData);
    }
}
