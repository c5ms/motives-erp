package com.motiveschina.erp.domain.shared.converter;

import com.motiveschina.erp.domain.shared.values.OrderNo;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderNoJpaConverter implements AttributeConverter<OrderNo, String> {

    @Override
    public String convertToDatabaseColumn(OrderNo attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.toString();
    }

    @Override
    public OrderNo convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return OrderNo.parse(dbData);
    }
}
