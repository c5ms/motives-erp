package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;

@Getter
@AllArgsConstructor
public enum CategoryType implements DomainEnum {
    FABRIC("FABRIC", "面料"),
    ACCESSORIES("ACCESSORIES", "辅料");

    private final String code;
    private final String label;

    public static Optional<CategoryType> ofCode(String code) {
        for (CategoryType orderType : values()) {
            if (orderType.code.equals(code)) {
                return Optional.of(orderType);
            }
        }
        return Optional.empty();
    }
}
