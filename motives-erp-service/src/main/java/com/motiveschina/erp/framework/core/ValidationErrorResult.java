package com.motiveschina.erp.framework.core;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Getter
@Accessors(chain = true)
public class ValidationErrorResult extends ErrorResult {

    private final List<Field> fields = new ArrayList<>();

    public ValidationErrorResult() {
        super("validate_failed", "Validate failed");
    }

    public static ValidationErrorResult empty() {
        return new ValidationErrorResult();
    }

    public ValidationErrorResult addField(String field, String error, String message) {
        this.fields.add(new Field(field, error, message));
        return this;
    }

    public void addField(Field field) {
        this.fields.add(field);
    }

    @Hidden
    public record Field(String field, String error, String message) {
    }
}
