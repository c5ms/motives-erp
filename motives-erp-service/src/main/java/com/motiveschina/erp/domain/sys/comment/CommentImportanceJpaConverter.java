package com.motiveschina.erp.domain.sys.comment;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class CommentImportanceJpaConverter implements AttributeConverter<CommentImportance, Integer> {

    @Override
    public Integer convertToDatabaseColumn(CommentImportance attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case NORMAL -> 0;
            case IMPORTANT -> 1;
        };
    }

    @Override
    public CommentImportance convertToEntityAttribute(Integer dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case 0 -> CommentImportance.NORMAL;
            case 1 -> CommentImportance.IMPORTANT;
            default -> CommentImportance.NORMAL;
        };
    }
}
