package com.motiveschina.erp.domain.core.model;

import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collection;

@Getter
@AllArgsConstructor
public enum CustomsProgress implements DomainEnum {
    NA("不报关"),
    NONE("未报关"),
    PENDING("待报关"),
    ONGOING("报关中"),
    COMPLETED("已报关");

    private final String label;

}