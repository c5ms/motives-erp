package com.motiveschina.erp.domain.financial.cost;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 成本类型
 * <p>
 * 支持RAW/MARKUP细分，覆盖所有成本场景
 * </p>
 *
 * <h3>成本类型说明</h3>
 * <ul>
 *   <li>FABRIC_RAW：面料原始成本（国内采购价）</li>
 *   <li>FABRIC_MARKUP：面料加价成本（国内主体卖给国外主体的加价）</li>
 *   <li>ACCESSORY_RAW：辅料原始成本</li>
 *   <li>ACCESSORY_MARKUP：辅料加价成本</li>
 *   <li>PROCESSING_RAW：加工费原始成本</li>
 *   <li>PROCESSING_MARKUP：加工费加价成本</li>
 *   <li>SHIPPING：船务费（不分RAW/MARKUP）</li>
 *   <li>TAX：税金（关税）</li>
 *   <li>COMMISSION：佣金</li>
 *   <li>INSPECTION：检品费</li>
 *   <li>OTHER：其他费用</li>
 * </ul>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>规则：物料成本和加工费区分RAW/MARKUP</li>
 *   <li>规则：船务费、税金、佣金等不分RAW/MARKUP</li>
 *   <li>规则：MARKUP成本仅出现在内部流转场景</li>
 * </ul>
 *
 * <h3>预留扩展</h3>
 * <ul>
 *   <li>预留：INSURANCE（保险费，CIF条款场景）</li>
 *   <li>预留：STORAGE（仓储费）</li>
 *   <li>预留：BANK_FEE（银行费用）</li>
 *   <li>预留：AGENCY_FEE（代理费）</li>
 *   <li>预留：EXCHANGE_GAIN/LOSS（汇率损益）</li>
 *   <li>预留：REBATE（返利）</li>
 *   <li>预留：QUALITY_CLAIM（质量索赔）</li>
 * </ul>
 */
public enum ShipmentCostLedgerType implements DomainEnum {
    FABRIC_RAW,        // 面料原始成本
    FABRIC_MARKUP,     // 面料加价成本
    ACCESSORY_RAW,     // 辅料原始成本
    ACCESSORY_MARKUP,  // 辅料加价成本
    PROCESSING_RAW,    // 加工费原始成本
    PROCESSING_MARKUP, // 加工费加价成本
    SHIPPING,          // 船务费
    TAX,               // 税金
    COMMISSION,        // 佣金
    INSPECTION,        // 检品费
    OTHER              // 其他费用
}
