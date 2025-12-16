package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItem;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementManager {


    private final SettlementRepository settlementRepository;

    /**
     * 创建结算项
     * @param materialPurchaseOrder
     */
    @Transactional(rollbackFor = Exception.class)
    public void generateSettlement(MaterialPurchaseOrder materialPurchaseOrder) {
        AssertionUtils.must(materialPurchaseOrder != null && materialPurchaseOrder.getId() != null, Settlement.SETTLEMENT_ERROR);
        //判断是否已经生成过结算项
        var existed = settlementRepository.queryOne(SettlementFilter.builder()
            .purchaseOrderId(materialPurchaseOrder.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildSettlement(materialPurchaseOrder);
        settlementRepository.save(settlement);
    }

    /**
     * 废除结算项
     * @param materialPurchaseOrder
     */
    @Transactional(rollbackFor = Exception.class)
    public void invalidateSettlement(MaterialPurchaseOrder materialPurchaseOrder) {
       //todo 后续实现，如果产生结算提交，不可作废
    }

    private Settlement buildSettlement(MaterialPurchaseOrder order) {
        //结算项类型匹配
        var type = resolveType(order.getMaterialCategory());
        AssertionUtils.must(type != null, Settlement.SETTLEMENT_TYPE_ERROR);

        var settlement = new Settlement();
        settlement.setPurchaseOrderId(order.getId());
        settlement.setPurchaseOrderNo(order.getNo().toString());
        settlement.setPurchaseContractNo(order.getCustomContractNo());
        settlement.setContractAmount(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
        settlement.setTotalAmount(BigDecimal.ZERO);
        settlement.setDeductionAmount(BigDecimal.ZERO);
        settlement.setAdditionAmount(BigDecimal.ZERO);
        settlement.setPayableAmount(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
        settlement.setPaidAmount(BigDecimal.ZERO);
        settlement.setUnpaidAmount(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
        settlement.setPendingAmount(BigDecimal.ZERO);
        settlement.setType(type);
        settlement.setCurrency(order.getCurrency());
        settlement.setPaymentMethod(order.getPaymentMethod());
        settlement.setStatus(SettlementStatus.PENDING);
        if (CollectionUtils.isNotEmpty(order.getItems())) {
            settlement.setItems(order.getItems().stream()
                .map(item -> buildItem(settlement, item))
                .toList());
        }
        return settlement;
    }
    private SettlementItem buildItem(Settlement settlement, MaterialPurchaseItem item) {
        var settlementItem = new SettlementItem();
        settlementItem.setSalesOrderId(item.getSalesOrderId());
        settlementItem.setSettlement(settlement);
        settlementItem.setPurchaseOrderItemId(item.getId());
        return settlementItem;
    }

    private SettlementBizType resolveType(MaterialCategory category) {
        return switch (category) {
            case FABRIC -> SettlementBizType.FABRIC_SETTLEMENT;
            case ACCESSORY -> SettlementBizType.ACCESSORY_SETTLEMENT;
        };
    }

}
