package com.motiveschina.erp.application.service.manager;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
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
    private final ProductionScheduleRepository productionScheduleRepository;


    public void generatePurchaseSettlement(MaterialPurchaseContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, "结算需求生成失败");
        var existed = settlementRequestRepository.findByPurchaseId(contract.getId());
        if (existed.isPresent()) return;
        var settlement = buildPurchaseSettlement(contract);
        settlementRequestRepository.save(settlement);
    }

    public void generateProductionSettlement(ProductionContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, "结算需求生成失败");
        var existed = settlementRequestRepository.findByProductionId(contract.getId());
        if (existed.isPresent()) return;
        var settlement = buildProductionSettlement(contract);
        settlementRequestRepository.save(settlement);
    }

    public void generateDeliverySettlement(DeliveryBooking booking) {
        AssertionUtils.must(booking != null && booking.getId() != null, "结算需求生成失败");
        var existed = settlementRequestRepository.findByDeliveryId(booking.getId());
        if (existed.isPresent()) return;
        var settlement = buildDeliverySettlement(booking);
        settlementRequestRepository.save(settlement);
    }


    public void invalidatePurchaseSettlement(MaterialPurchaseContract contract) {
        var settlement = settlementRequestRepository.findByPurchaseId(contract.getId());
        if (settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), "已生成结算单，不允许作废");
            settlementRequestRepository.delete(settle);
        }
    }

    private SettlementRequest buildPurchaseSettlement(MaterialPurchaseContract contract) {
        //结算需求类型匹配
        var type = resolveType(contract.getMaterialCategory());
        AssertionUtils.must(type != null, "结算需求类型有误");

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
                allSettlementItems.add(buildPurchaseSettlementItem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    public void invalidateProductionSettlement(ProductionContract contract) {
        var settlement = settlementRequestRepository.findByProductionId(contract.getId());
        if (settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), "已生成结算单，不允许作废");
            settlementRequestRepository.delete(settle);
        }
    }

    public void invalidateDeliverySettlement(DeliveryBooking booking) {
        var settlement = settlementRequestRepository.findByDeliveryId(booking.getId());
        if (settlement.isPresent()) {
            var settle = settlement.get();
            AssertionUtils.must(CollectionUtils.isEmpty(settle.getOrders()), "已生成结算单，不允许作废");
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
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        if (CollectionUtils.isNotEmpty(schedules)) {
            List<SettlementRequestItem> allSettlementItems = Lists.newArrayList();
            schedules.forEach(item -> {
                allSettlementItems.add(buildProductionSettlementItem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    private SettlementRequest buildDeliverySettlement(DeliveryBooking booking) {
        //结算需求类型匹配
        var type = SettlementRequestBizType.DELIVERY_SETTLEMENT;
        var settlement = new SettlementRequest();
        settlement.setCustomer(booking.getCustomer());
        settlement.setDeliveryId(booking.getId());
        settlement.setProductionContractNo(booking.getNo().toString());
        var fee = settlement.getFee();
        fee.setContractAmount(booking.getTotalAmount());
        fee.setOtherAmount(BigDecimal.ZERO);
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
        settlement.setCurrency(booking.getCurrency());
//      settlement.setPaymentMethod(booking.getPaymentMethod());
        settlement.setStatus(SettlementRequestStatus.PENDING);
        if (CollectionUtils.isNotEmpty(booking.getFees())) {
            List<SettlementRequestItem> allSettlementItems = Lists.newArrayList();
            booking.getFees().forEach(item -> {
                allSettlementItems.add(buildDeliverySettlementItem(settlement, item));
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }

    private SettlementRequestItem buildPurchaseSettlementItem(SettlementRequest settlement, MaterialPurchaseContractEntry item) {
        SettlementRequestItem settlementItem = new SettlementRequestItem();
        settlementItem.setBulkOrderId(item.getBulkOrderId());
        settlementItem.setSettlementRequest(settlement);
        settlementItem.setPurchaseItemId(item.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementRequestItem buildProductionSettlementItem(SettlementRequest settlement, ProductionSchedule schedule) {
        SettlementRequestItem settlementItem = new SettlementRequestItem();
        settlementItem.setBulkOrderId(schedule.getBulkOrder().getId());
        settlementItem.setSettlementRequest(settlement);
        settlementItem.setProductionItemId(schedule.getId());
        settlementItem.setSettledQuantity(BigDecimal.ZERO);
        return settlementItem;
    }

    private SettlementRequestItem buildDeliverySettlementItem(SettlementRequest settlement, DeliveryBookingFee item) {
        SettlementRequestItem settlementItem = new SettlementRequestItem();
        settlementItem.setSettlementRequest(settlement);
        settlementItem.setDeliveryItemId(item.getId());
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
