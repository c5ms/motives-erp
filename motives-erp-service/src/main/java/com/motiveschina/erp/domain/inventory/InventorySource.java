package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventorySource {
    // 大货订单
    //@Column(name = "unit_bulk_order_id")
    private Long bulkOrderId;

    // 采购合同
   // @Column(name = "unit_purchase_contract_id")
    private Long purchaseContractId;
}
