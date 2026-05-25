package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.poi.ss.formula.functions.Na;

@Getter
@AllArgsConstructor
public enum ShipmentProgress implements DomainEnum {
    NA("不出运"),
    NONE("未出运"),
    PENDING("待出运"),
    ONGOING("出运中"),
    COMPLETED("已出运");

    private final String label;

}
