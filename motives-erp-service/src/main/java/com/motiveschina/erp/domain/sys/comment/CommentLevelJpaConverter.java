package com.motiveschina.erp.domain.sys.comment;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class CommentLevelJpaConverter implements AttributeConverter<CommentLevel, Integer> {

    @Override
    public Integer convertToDatabaseColumn(CommentLevel attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case COMMENT -> 1;
            case REPLY -> 2;
        };
    }

    @Override
    public CommentLevel convertToEntityAttribute(Integer dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case 1 -> CommentLevel.COMMENT;
            case 2 -> CommentLevel.REPLY;
            default -> CommentLevel.COMMENT;
        };
    }
}
