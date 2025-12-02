package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialRequirementStatus implements DomainEnum {
    PENDING("PENDING", "待采购"),
    CANCELED("CANCELED", "已撤销"),
    PURCHASING("PURCHASING", "采购中"),
    COMPLETED("COMPLETED", "已采购");

    private final String code;
    private final String label;
}
