package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 内部交易台账业务类型
 * <p>
 * 场景：物料出口报关入账、大货走货消耗出账
 * </p>
 */
@Getter
@AllArgsConstructor
public enum MaterialIntercompanyBizType implements DomainEnum {
    MATERIAL_SHIPMENT,
    BULK_SHIPMENT
}