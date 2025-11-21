package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;

@Getter
@AllArgsConstructor
public enum MaterialCategory implements DomainEnum {
    FABRIC("FABRIC", "面料"),
    ACCESSORY("ACCESSORY", "辅料");

    private final String code;
    private final String label;

}
