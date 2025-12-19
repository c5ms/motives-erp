package com.motiveschina.erp.application.service.support;

import com.google.common.collect.Lists;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
        settlement.setPurchaseContractNo(order.getMaterialPurchaseContract().getCustomContractNo());
        settlement.getSettlementFee().setContractAmount(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
        settlement.getSettlementFee().setTotalAmount(BigDecimal.ZERO);
        settlement.getSettlementFee().setDeductionAmount(BigDecimal.ZERO);
        settlement.getSettlementFee().setAdditionAmount(BigDecimal.ZERO);
        settlement.getSettlementFee().setPayableAmount(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
        settlement.getSettlementFee().setPaidAmount(BigDecimal.ZERO);
        settlement.getSettlementFee().setUnpaidAmount(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
        settlement.getSettlementFee().setPendingAmount(BigDecimal.ZERO);
        settlement.setType(type);
        settlement.setCurrency(order.getCurrency());
        settlement.setPaymentMethod(order.getMaterialPurchaseContract().getPaymentMethod());
        settlement.setStatus(SettlementStatus.PENDING);
        if (CollectionUtils.isNotEmpty(order.getItems())) {
            List<SettlementItem> allSettlementItems = Lists.newArrayList();
            order.getItems().forEach(item -> {
                if (CollectionUtils.isNotEmpty(item.getDetails())) {
                    allSettlementItems.addAll(buildItem(settlement, item));
                }
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }
    private List<SettlementItem> buildItem(Settlement settlement, MaterialPurchaseItem item) {
        return item.getDetails().stream()
            .map(detail -> {
                SettlementItem settlementItem = new SettlementItem();
                settlementItem.setSalesOrderId(detail.getSalesOrderId());
                settlementItem.setSettlement(settlement);
                settlementItem.setPurchaseOrderItemId(detail.getId());
                return settlementItem;
            })
            .collect(Collectors.toList());
    }

    private SettlementBizType resolveType(MaterialCategory category) {
        return switch (category) {
            case FABRIC -> SettlementBizType.FABRIC_SETTLEMENT;
            case ACCESSORY -> SettlementBizType.ACCESSORY_SETTLEMENT;
        };
    }

}
