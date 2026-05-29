package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.financial.invoice.GarmentInvoiceCounterpart;
import com.motiveschina.erp.domain.financial.invoice.GarmentInvoiceCounterpartItem;
import com.motiveschina.erp.domain.financial.invoice.GarmentInvoiceCounterpartRepository;
import com.motiveschina.erp.domain.financial.invoice.GarmentInvoiceCounterpartStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成衣发票对开管理器
 * <p>
 * 职责：协调成本单提交/撤销时自动创建/删除对开记录
 * </p>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>成本生效 → autoCreateIfNeeded → BulkCostService.submit()</li>
 *   <li>成本撤销 → checkAndDeleteDraftCounterpart → BulkCostService.revoke()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class GarmentInvoiceCounterpartManager {

    private final GarmentInvoiceCounterpartRepository repository;
    private final BulkMaterialCostRepository bulkMaterialCostRepository;

    /**
     * 成本提交后自动创建对开记录（如果满足条件）
     */
    @Transactional(rollbackFor = Exception.class)
    public void autoCreateIfNeeded(BulkShipment shipment) {
        if (shipment == null || shipment.getId() == null) {
            return;
        }
        if (repository.existsByShipmentId(shipment.getId())) {
            return;
        }
        if (!canCreateCounterpart(shipment)) {
            return;
        }
        createCounterpart(shipment);
    }

    /**
     * 成本撤销前检查并删除草稿对开记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void checkAndDeleteDraftCounterpart(BulkShipment shipment) {
        if (shipment == null || shipment.getId() == null) {
            return;
        }
        var counterpart = repository.findByShipmentId(shipment.getId()).orElse(null);
        if (counterpart == null) {
            return;
        }
        AssertionUtils.must(counterpart.canDelete(),
            "出货单 " + (shipment.getNo() != null ? shipment.getNo().toString() : shipment.getId()) + " 已存在生效的对开记录，请先撤销对开");
        repository.delete(counterpart);
    }

    /**
     * 检查出货单是否满足对开条件
     */
    private boolean canCreateCounterpart(BulkShipment shipment) {
        if (shipment.getOutboundFactory() == null || shipment.getOutboundFactory().getRegion() == Region.OVERSEAS) {
            return false;
        }
        if (!Boolean.TRUE.equals(shipment.getIsSettled())) {
            return false;
        }
        if (!Boolean.TRUE.equals(shipment.getIsCost())) {
            return false;
        }
        var schedule = shipment.getProductionSchedule();
        if (schedule == null || schedule.getContract() == null) {
            return false;
        }
        return "CNY".equals(schedule.getContract().getPaymentCurrency());
    }

    /**
     * 创建对开记录
     */
    private void createCounterpart(BulkShipment shipment) {
        var counterpart = new GarmentInvoiceCounterpart();
        counterpart.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_GARMENT_INVOICE_COUNTERPART));
        counterpart.setShipment(shipment);
        counterpart.setCompany(shipment.getSettlementCompany());
        counterpart.setOutboundFactory(shipment.getOutboundFactory());
        counterpart.setCustomer(shipment.getCustomer());
        counterpart.setStyle(shipment.getStyle());
        counterpart.setProcessingAmount(calculateProcessingAmount(shipment));
        counterpart.setStatus(GarmentInvoiceCounterpartStatus.DRAFT);

        var materialCosts = bulkMaterialCostRepository.findByBulkShipmentIdInWithDetails(List.of(shipment.getId()))
            .stream()
            .filter(mc -> "CNY".equals(mc.getCurrency()))
            .toList();

        for (var mc : materialCosts) {
            var item = GarmentInvoiceCounterpartItem.from(mc);
            counterpart.addItem(item);
        }

        counterpart.calculateTotals();
        repository.save(counterpart);
    }

    // 公式：加工费 = 结算金额 + 入成本扣补款 + 费用分摊
    private BigDecimal calculateProcessingAmount(BulkShipment shipment) {
        BigDecimal amount = BigDecimal.ZERO;
        if (shipment.getSettledAmount() != null) {
            amount = amount.add(shipment.getSettledAmount());
        }
        // 规则：只使用入成本的扣补款
        if (shipment.getFeeAmountForCost() != null) {
            amount = amount.add(shipment.getFeeAmountForCost());
        }
        if (shipment.getAllocatedFeeAmount() != null) {
            amount = amount.add(shipment.getAllocatedFeeAmount());
        }
        return amount;
    }
}
