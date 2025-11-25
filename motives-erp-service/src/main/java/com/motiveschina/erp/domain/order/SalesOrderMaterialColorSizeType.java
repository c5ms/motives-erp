package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderMaterialColorSizeType implements DomainEnum {

    GENERAL("GENERAL", "通用"),
    SIZE_ONLY("SIZE_ONLY", "分码"),
    COLOR_ONLY("COLOR_ONLY", "分色"),
    COLOR_AND_SIZE("COLOR_AND_SIZE", "分色分码");

    private final String code;
    private final String label;
}
