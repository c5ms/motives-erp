package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 归属主体类型
 * <p>
 * 支持公司、工厂、集团三种归属
 * </p>
 */
public enum OwnerType implements DomainEnum {
    COMPANY,  // 公司主体
    FACTORY,  // 加工厂
    GROUP     // 集团
}