package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExportProgress implements DomainEnum {
    NA("不出口"),
    NONE("未出口"),
    PENDING("待出口"),
    ONGOING("出口中"),
    COMPLETED("已出口");

    private final String label;

}
