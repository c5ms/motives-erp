package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialNature implements DomainEnum {
    /**
     * 裁剪类
     */
    CUTTING,
    /**
     * 生产类
     */
    PRODUCTION,
    /**
     * 包装类
     */
    PACKAGING;
}
