package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SampleOrderResult implements DomainEnum {
    // 待确认
    PENDING,
    // 确认中
    CONFIRMING,
    // 已满意
    SATISFIED,
    // 不满意
    UNSATISFIED,
    // 已放弃
    ABANDONED
}
