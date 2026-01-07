package com.motiveschina.erp.application.service.manager;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.ProductionContract;
import com.motiveschina.erp.domain.production.ProductionContractItem;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractEntry;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementManager {


    private final SettlementRepository settlementRepository;


    @Transactional(rollbackFor = Exception.class)
    public void generatePurchaseSettlement(PurchaseContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, Settlement.SETTLEMENT_ERROR);
        //判断是否已经生成过结算项
        var existed = settlementRepository.queryOne(SettlementFilter.builder()
            .purchaseId(contract.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildPurchaseSettlement(contract);
        settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void generateProductionSettlement(ProductionContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, Settlement.SETTLEMENT_ERROR);
        //判断是否已经生成过结算项
        var existed = settlementRepository.queryOne(SettlementFilter.builder()
            .purchaseId(contract.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildProductionSettlement(contract);
        settlementRepository.save(settlement);
    }


    @Transactional(rollbackFor = Exception.class)
    public void invalidatePurchaseSettlement(PurchaseContract contract) {
      var settlement = settlementRepository.findByPurchaseId(contract.getId());
           if(settlement.isPresent()) {
               var settle = settlement.get();
               AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), Settlement.SETTLEMENT_HAS_ORDER);
               settlementRepository.delete(settle);
           }
    }

    private Settlement buildPurchaseSettlement(PurchaseContract contract) {
        //结算项类型匹配
        var type = resolveType(contract.getMaterialCategory());
        AssertionUtils.must(type != null, Settlement.SETTLEMENT_TYPE_ERROR);

        var settlement = new Settlement();
        settlement.setPurchaseId(contract.getId());
        settlement.setPurchaseContractNo(contract.getNo().toString());
        settlement.setPurchaseCustomContractNo("1");
        var fee = settlement.getFee();
        fee.setContractAmount(contract.getAmount().getTotalAmountWithTax());
        BigDecimal otherFee = contract.getExtraAmount();
        fee.setOtherAmount(otherFee);
        fee.setTotalAmount(fee.getContractAmount());
        fee.setSettlementAmount(BigDecimal.ZERO);
        fee.setDeductionAmount(BigDecimal.ZERO);
        fee.setAdditionAmount(BigDecimal.ZERO);
        fee.setPaidAmount(BigDecimal.ZERO);
        settlement.setFee(fee);
        settlement.setHasOtherFee(Boolean.FALSE);
        if (fee.getOtherAmount().compareTo(BigDecimal.ZERO) > 0) {
            settlement.setHasOtherFee(Boolean.TRUE);
        }
        settlement.setOtherFeeSettled(Boolean.FALSE);
        settlement.setType(type);
        settlement.setCurrency(contract.getCurrency());
        settlement.setPaymentMethod(contract.getPaymentMethod());
        settlement.setStatus(SettlementStatus.PENDING);
        if (CollectionUtils.isNotEmpty(contract.getEntries())) {
            List<SettlementItem> allSettlementItems = Lists.newArrayList();
            contract.getEntries().forEach(item -> {
                allSettlementItems.add(buildPurchaseSettlementitem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    private Settlement buildProductionSettlement(ProductionContract contract) {
        //结算项类型匹配
        var type = SettlementBizType.PRODUCTION_SETTLEMENT;
        var settlement = new Settlement();
        settlement.setProductionId(contract.getId());
        settlement.setProductionContractNo(contract.getNo().toString());
        var fee = settlement.getFee();
        fee.setContractAmount(contract.getAmount().getTotalAmountWithTax());
        BigDecimal otherFee = contract.getExtraAmount();
        fee.setOtherAmount(otherFee);
        fee.setTotalAmount(fee.getContractAmount());
        fee.setSettlementAmount(BigDecimal.ZERO);
        fee.setDeductionAmount(BigDecimal.ZERO);
        fee.setAdditionAmount(BigDecimal.ZERO);
        fee.setPaidAmount(BigDecimal.ZERO);
        settlement.setFee(fee);
        settlement.setHasOtherFee(Boolean.FALSE);
        if (fee.getOtherAmount().compareTo(BigDecimal.ZERO) > 0) {
            settlement.setHasOtherFee(Boolean.TRUE);
        }
        settlement.setOtherFeeSettled(Boolean.FALSE);
        settlement.setType(type);
        settlement.setCurrency(contract.getPaymentCurrency());
        settlement.setPaymentMethod(contract.getPaymentMethod());
        settlement.setStatus(SettlementStatus.PENDING);
        if (CollectionUtils.isNotEmpty(contract.getItems())) {
            List<SettlementItem> allSettlementItems = Lists.newArrayList();
            contract.getItems().forEach(item -> {
                allSettlementItems.add(buildProductionSettlementItem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    @Transactional(rollbackFor = Exception.class)
    public void invalidateProductionSettlement(ProductionContract contract) {
        var settlement = settlementRepository.findByPurchaseId(contract.getId());
        if(settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), Settlement.SETTLEMENT_HAS_ORDER);
            settlementRepository.delete(settle);
        }
    }

    private SettlementItem buildPurchaseSettlementitem(Settlement settlement, PurchaseContractEntry item) {
        SettlementItem settlementItem = new SettlementItem();
        settlementItem.setBulkOrderId(item.getBulkOrderId());
        settlementItem.setSettlement(settlement);
        settlementItem.setPurchaseItemId(item.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementItem buildProductionSettlementItem(Settlement settlement, ProductionContractItem item) {
        SettlementItem settlementItem = new SettlementItem();
        settlementItem.setBulkOrderId(item.getBulkOrderId());
        settlementItem.setSettlement(settlement);
        settlementItem.setProductionItemId(item.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementBizType resolveType(MaterialCategory category) {
        return switch (category) {
            case FABRIC -> SettlementBizType.FABRIC_SETTLEMENT;
            case ACCESSORY -> SettlementBizType.ACCESSORY_SETTLEMENT;
        };
    }

}
