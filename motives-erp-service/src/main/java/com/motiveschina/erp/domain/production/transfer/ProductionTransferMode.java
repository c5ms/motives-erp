package com.motiveschina.erp.domain.production.transfer;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 调厂模式
 * <p>
 * 注意：仅支持全部调厂（FULL），部分调厂场景请使用"拆分排产"功能
 */
public enum ProductionTransferMode implements DomainEnum {

    /**
     * 全部调厂
     */
    FULL,
}
