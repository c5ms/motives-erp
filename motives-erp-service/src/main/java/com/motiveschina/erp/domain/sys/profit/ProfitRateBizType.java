package com.motiveschina.erp.domain.sys.profit;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProfitRateBizType implements DomainEnum {

    BULK("成衣"),
    MATERIAL("物料");

    private final String title;
}
