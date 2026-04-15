package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料需求分类
 * <p>
 * 区分大货物料需求和随单物料需求
 * </p>
 */
public enum MaterialRequestCategory implements DomainEnum {
    BULK,
    VAS
}