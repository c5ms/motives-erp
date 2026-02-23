package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SampleOrderType implements DomainEnum {
    // 首次打样
    INITIAL,

    // 修改打样
    REVISION,

    // 重新打样
    REWORK
}
