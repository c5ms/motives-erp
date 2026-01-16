package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialCategory implements DomainEnum {
    /**
     * 面料
     */
    FABRIC(1, "面料"),
    /**
     * 辅料
     */
    ACCESSORY(2, "辅料");

    private final int code;
    private final String label;
}
