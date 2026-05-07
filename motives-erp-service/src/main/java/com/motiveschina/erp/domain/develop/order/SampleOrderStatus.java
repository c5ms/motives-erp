package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 成衣样品单状态
 */
public enum SampleOrderStatus implements DomainEnum {
    DRAFT,           // 草稿（编辑中）
    SUBMITTED,       // 已提交（等待排产）
    SCHEDULED,       // 已排产（等待生产）
    IN_PRODUCTION,   // 生产中
    QUALITY_CHECK,   // 质量确认
    COMPLETED,       // 已完成
    CANCELED,        // 已取消
    
    // 兼容旧状态
    ONGOING          // 进行中（兼容旧数据）
}
