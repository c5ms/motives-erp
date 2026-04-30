package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 贸易条款
 */
public enum TradeTerm implements DomainEnum {
    FOB,   // 离港成本
    CFR,   // 成本加运费
    CIF,   // 成本加保险费加运费
    DDP,   // 完税后交货
    LDP    // 完税后交货（第三方清关）
}