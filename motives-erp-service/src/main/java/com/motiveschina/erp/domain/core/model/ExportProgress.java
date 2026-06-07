package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExportProgress implements DomainEnum {
    NONE("未报关"),
    PROCESSING("报关中"),
    COMPLETED("已报关"),
    CANCELLED("已退关");

    private final String label;

}
