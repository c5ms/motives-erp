package com.motiveschina.erp.application.service.manager;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.domain.production.contract.ProductionContractItem;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementManager {


    private final SettlementRequestRepository settlementRequestRepository;


    public void generatePurchaseSettlement(MaterialPurchaseContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, SettlementRequest.SETTLEMENT_ERROR);
        //判断是否已经生成过结算需求
        var existed = settlementRequestRepository.queryOne(SettlementRequestFilter.builder()
            .purchaseId(contract.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildPurchaseSettlement(contract);
        settlementRequestRepository.save(settlement);
    }

    public void generateProductionSettlement(ProductionContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, SettlementRequest.SETTLEMENT_ERROR);
        //判断是否已经生成过结算需求
        var existed = settlementRequestRepository.queryOne(SettlementRequestFilter.builder()
            .purchaseId(contract.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildProductionSettlement(contract);
        settlementRequestRepository.save(settlement);
    }

    public void generateDeliverySettlement(ProductionContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, SettlementRequest.SETTLEMENT_ERROR);
        //判断是否已经生成过结算需求
        var existed = settlementRequestRepository.queryOne(SettlementRequestFilter.builder()
            .deliveryId(contract.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildDeliverySettlement(contract);
        settlementRequestRepository.save(settlement);
    }


    public void invalidatePurchaseSettlement(MaterialPurchaseContract contract) {
        var settlement = settlementRequestRepository.findByPurchaseId(contract.getId());
        if (settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), SettlementRequest.SETTLEMENT_HAS_ORDER);
            settlementRequestRepository.delete(settle);
        }
    }

    private SettlementRequest buildPurchaseSettlement(MaterialPurchaseContract contract) {
        //结算需求类型匹配
        var type = resolveType(contract.getMaterialCategory());
        AssertionUtils.must(type != null, SettlementRequest.SETTLEMENT_TYPE_ERROR);

        var settlement = new SettlementRequest();
        settlement.setCustomer(contract.getCustomer());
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
        settlement.setStatus(SettlementRequestStatus.PENDING);
        if (CollectionUtils.isNotEmpty(contract.getEntries())) {
            List<SettlementRequestItem> allSettlementItems = Lists.newArrayList();
            contract.getEntries().forEach(item -> {
                allSettlementItems.add(buildPurchaseSettlementitem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }
    public void invalidateProductionSettlement(ProductionContract contract) {
        var settlement = settlementRequestRepository.findByPurchaseId(contract.getId());
        if(settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), SettlementRequest.SETTLEMENT_HAS_ORDER);
            settlementRequestRepository.delete(settle);
        }
    }

    public void invalidateDeliverySettlement(ProductionContract contract) {
        var settlement = settlementRequestRepository.findByDeliveryId(contract.getId());
        if(settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), SettlementRequest.SETTLEMENT_HAS_ORDER);
            settlementRequestRepository.delete(settle);
        }
    }

    private SettlementRequest buildProductionSettlement(ProductionContract contract) {
        //结算需求类型匹配
        var type = SettlementRequestBizType.PRODUCTION_SETTLEMENT;
        var settlement = new SettlementRequest();
        settlement.setCustomer(contract.getCustomer());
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
        settlement.setStatus(SettlementRequestStatus.PENDING);
        if (CollectionUtils.isNotEmpty(contract.getItems())) {
            List<SettlementRequestItem> allSettlementItems = Lists.newArrayList();
            contract.getItems().forEach(item -> {
                allSettlementItems.add(buildProductionSettlementItem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    private SettlementRequest buildDeliverySettlement(ProductionContract contract) {
        //结算需求类型匹配
        var type = SettlementRequestBizType.DELIVERY_SETTLEMENT;
        var settlement = new SettlementRequest();
        settlement.setCustomer(contract.getCustomer());
        settlement.setDeliveryId(contract.getId());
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
        settlement.setStatus(SettlementRequestStatus.PENDING);
        if (CollectionUtils.isNotEmpty(contract.getItems())) {
            List<SettlementRequestItem> allSettlementItems = Lists.newArrayList();
            contract.getItems().forEach(item -> {
                allSettlementItems.add(buildDeliverySettlementItem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    private SettlementRequestItem buildPurchaseSettlementitem(SettlementRequest settlement, MaterialPurchaseContractEntry item) {
        SettlementRequestItem settlementItem = new SettlementRequestItem();
        settlementItem.setBulkOrderId(item.getBulkOrderId());
        settlementItem.setSettlementRequest(settlement);
        settlementItem.setPurchaseItemId(item.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementRequestItem buildProductionSettlementItem(SettlementRequest settlement, ProductionContractItem item) {
        SettlementRequestItem settlementItem = new SettlementRequestItem();
        settlementItem.setBulkOrderId(item.getBulkOrderId());
        settlementItem.setSettlementRequest(settlement);
        settlementItem.setProductionItemId(item.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementRequestItem buildDeliverySettlementItem(SettlementRequest settlement, ProductionContractItem item) {
        SettlementRequestItem settlementItem = new SettlementRequestItem();
        settlementItem.setBulkOrderId(item.getBulkOrderId());
        settlementItem.setSettlementRequest(settlement);
        settlementItem.setProductionItemId(item.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementRequestBizType resolveType(MaterialCategory category) {
        return switch (category) {
            case FABRIC -> SettlementRequestBizType.FABRIC_SETTLEMENT;
            case ACCESSORY -> SettlementRequestBizType.ACCESSORY_SETTLEMENT;
        };
    }

}
