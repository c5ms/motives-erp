package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.GarmentInvoiceCounterpartConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.FinancialManager;
import com.motiveschina.erp.application.model.command.GarmentInvoiceCounterpartItemSaveCommand;
import com.motiveschina.erp.application.model.dto.GarmentInvoiceCounterpartDto;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.GarmentInvoiceCounterpart;
import com.motiveschina.erp.domain.financial.GarmentInvoiceCounterpartItem;
import com.motiveschina.erp.domain.financial.GarmentInvoiceCounterpartRepository;
import com.motiveschina.erp.domain.financial.GarmentInvoiceCounterpartStatus;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.financial.InvoiceUsageDetail;
import com.motiveschina.erp.domain.financial.InvoiceUsageDetailRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GarmentInvoiceCounterpartService {

    private final GarmentInvoiceCounterpartRepository repository;
    private final GarmentInvoiceCounterpartConverter converter;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkMaterialCostRepository bulkMaterialCostRepository;
    private final FinancialManager financialManager;
    private final InvoiceUsageDetailRepository invoiceUsageDetailRepository;
    private final InvoiceRepository invoiceRepository;

    @Transactional(readOnly = true)
    public Page<GarmentInvoiceCounterpartDto> query(String no, String status, Long companyId, Long outboundFactoryId, Long customerId, Long styleId, Pageable pageable) {
        var spec = Specifications.query(GarmentInvoiceCounterpart.class)
            .and(StringUtils.isNotBlank(no), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + no.trim() + "%"))
            .and(StringUtils.isNotBlank(status), (root, q, b) -> b.equal(root.get("status"), GarmentInvoiceCounterpartStatus.valueOf(status)))
            .and(companyId != null, (root, q, b) -> b.equal(root.get("company").get("id"), companyId))
            .and(outboundFactoryId != null, (root, q, b) -> b.equal(root.get("outboundFactory").get("id"), outboundFactoryId))
            .and(customerId != null, (root, q, b) -> b.equal(root.get("customer").get("id"), customerId))
            .and(styleId != null, (root, q, b) -> b.equal(root.get("style").get("id"), styleId))
            .getSpec();

        var page = repository.findAll(spec, pageable);
        var dtos = page.getContent().stream()
            .map(entity -> {
                var items = repository.findByIdWithItems(entity.getId())
                    .map(GarmentInvoiceCounterpart::getItems)
                    .orElse(List.of());
                entity.setItems(items);
                
                var receiptItemIds = items.stream()
                    .map(i -> i.getMaterialCost() != null && i.getMaterialCost().getReceiptItem() != null
                        ? i.getMaterialCost().getReceiptItem().getId() : null)
                    .filter(Objects::nonNull)
                    .toList();
                var invoiceMatchInfoMap = buildInvoiceMatchInfo(receiptItemIds);
                
                var dto = converter.toDtoWithInvoiceMatch(entity, invoiceMatchInfoMap);
                return dto;
            })
            .toList();
        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Optional<GarmentInvoiceCounterpartDto> getById(Long id) {
        return repository.findByIdWithDetails(id)
            .map(entity -> {
                var items = repository.findByIdWithItems(id)
                    .map(GarmentInvoiceCounterpart::getItems)
                    .orElse(List.of());
                entity.setItems(items);
                
                var receiptItemIds = items.stream()
                    .map(i -> i.getMaterialCost() != null && i.getMaterialCost().getReceiptItem() != null
                        ? i.getMaterialCost().getReceiptItem().getId() : null)
                    .filter(Objects::nonNull)
                    .toList();
                var invoiceMatchInfoMap = buildInvoiceMatchInfo(receiptItemIds);
                
                return converter.toDtoWithInvoiceMatch(entity, invoiceMatchInfoMap);
            });
    }

    private Map<Long, List<String>> buildInvoiceMatchInfo(List<Long> receiptItemIds) {
        if (receiptItemIds.isEmpty()) return Map.of();

        var usageDetails = invoiceUsageDetailRepository.findAllByReceiptItemIds(receiptItemIds);

        var invoiceIds = usageDetails.stream()
            .map(InvoiceUsageDetail::getInvoiceId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        var invoices = invoiceRepository.findAllById(invoiceIds);
        var invoiceNoById = invoices.stream()
            .collect(Collectors.toMap(Invoice::getId, Invoice::getInvoiceNo));

        return usageDetails.stream()
            .collect(Collectors.groupingBy(
                d -> d.getMatchItem().getMaterialPurchaseReceiptItemId(),
                Collectors.mapping(
                    d -> invoiceNoById.getOrDefault(d.getInvoiceId(), ""),
                    Collectors.toList()
                )
            ))
            .entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().stream()
                    .filter(s -> s != null && !s.isEmpty())
                    .distinct()
                    .toList()
            ));
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentInvoiceCounterpartDto create(Long shipmentId) {
        AssertionUtils.must(shipmentId != null, "出货单ID不能为空");

        var shipment = bulkShipmentRepository.findById(shipmentId)
            .orElseThrow(() -> BusinessException.of("出货单不存在"));

        AssertionUtils.must(!repository.existsByShipmentId(shipmentId), "出货单已存在对开记录");
        AssertionUtils.must(shipment.getOutboundFactory() != null && !Boolean.TRUE.equals(shipment.getOutboundFactory().getIsOversea()), "出货工厂必须是国内工厂");
        AssertionUtils.must(Boolean.TRUE.equals(shipment.getIsSettled()), "出货单未结算");
        AssertionUtils.must(Boolean.TRUE.equals(shipment.getIsCost()), "出货单未做成本");

        var schedule = shipment.getProductionSchedule();
        AssertionUtils.must(schedule != null && schedule.getContract() != null, "出货单未关联加工合同");
        AssertionUtils.must("CNY".equals(schedule.getContract().getPaymentCurrency()), "加工合同币种必须为CNY");

        var counterpart = new GarmentInvoiceCounterpart();
        counterpart.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_GARMENT_INVOICE_COUNTERPART));
        counterpart.setShipment(shipment);
        counterpart.setCompany(shipment.getSettlementCompany());
        counterpart.setOutboundFactory(shipment.getOutboundFactory());
        counterpart.setCustomer(shipment.getCustomer());
        counterpart.setStyle(shipment.getStyle());
        counterpart.setProcessingAmount(calculateProcessingAmount(shipment));
        counterpart.setStatus(GarmentInvoiceCounterpartStatus.DRAFT);

        var materialCosts = bulkMaterialCostRepository.findByBulkShipmentIdInWithDetails(List.of(shipmentId))
            .stream()
            .filter(mc -> "CNY".equals(mc.getCurrency()))
            .toList();

        for (var mc : materialCosts) {
            var item = GarmentInvoiceCounterpartItem.from(mc);
            counterpart.addItem(item);
        }

        counterpart.calculateTotals();
        repository.save(counterpart);

        return getById(counterpart.getId()).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentInvoiceCounterpartDto save(Long id, List<GarmentInvoiceCounterpartItemSaveCommand> items) {
        var counterpart = repository.findByIdWithItems(id)
            .orElseThrow(() -> BusinessException.of("对开记录不存在"));

        AssertionUtils.must(counterpart.canEdit(), "只有草稿可编辑");

        for (var cmd : items) {
            var item = counterpart.getItems().stream()
                .filter(i -> Objects.equals(i.getId(), cmd.getId()))
                .findFirst()
                .orElse(null);
            if (item != null) {
                item.setCounterpartAmountWithCalculation(cmd.getCounterpartAmount());
                if (cmd.getRemark() != null) {
                    item.setRemark(cmd.getRemark());
                }
            }
        }

        counterpart.calculateTotals();
        repository.save(counterpart);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentInvoiceCounterpartDto markAllCounterparted(Long id) {
        var counterpart = repository.findByIdWithItems(id)
            .orElseThrow(() -> BusinessException.of("对开记录不存在"));

        AssertionUtils.must(counterpart.canEdit(), "只有草稿可编辑");

        counterpart.markAllCounterparted();
        repository.save(counterpart);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentInvoiceCounterpartDto markAllExcluded(Long id) {
        var counterpart = repository.findByIdWithItems(id)
            .orElseThrow(() -> BusinessException.of("对开记录不存在"));

        AssertionUtils.must(counterpart.canEdit(), "只有草稿可编辑");

        counterpart.markAllExcluded();
        repository.save(counterpart);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentInvoiceCounterpartDto submit(Long id) {
        var counterpart = repository.findByIdWithItems(id)
            .orElseThrow(() -> BusinessException.of("对开记录不存在"));

        AssertionUtils.must(counterpart.canSubmit(), "只有草稿可提交");

        var operator = ServiceUtils.getCurrentUser().getName();
        counterpart.submit(operator);

        for (var item : counterpart.getItems()) {
            if (item.getMaterialCost() != null && item.getMaterialCost().getReceiptItem() != null
                && item.getCounterpartAmount() != null && item.getCounterpartAmount().compareTo(BigDecimal.ZERO) > 0) {
                financialManager.syncInvoiceInfoFromMatch(item.getMaterialCost().getReceiptItem().getId(), List.of(), item.getCounterpartAmount());
            }
        }

        repository.save(counterpart);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public GarmentInvoiceCounterpartDto revoke(Long id) {
        var counterpart = repository.findByIdWithItems(id)
            .orElseThrow(() -> BusinessException.of("对开记录不存在"));

        AssertionUtils.must(counterpart.canRevoke(), "只有已生效可撤销");

        for (var item : counterpart.getItems()) {
            if (item.getMaterialCost() != null && item.getMaterialCost().getReceiptItem() != null) {
                financialManager.clearInvoiceInfo(item.getMaterialCost().getReceiptItem().getId());
            }
        }

        var operator = ServiceUtils.getCurrentUser().getName();
        counterpart.revoke(operator);
        repository.save(counterpart);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var counterpart = repository.findById(id)
            .orElseThrow(() -> BusinessException.of("对开记录不存在"));

        AssertionUtils.must(counterpart.canDelete(), "只有草稿可删除");
        repository.delete(counterpart);
    }

    // 公式：加工费 = 结算金额 + 扣补款总额
    private BigDecimal calculateProcessingAmount(BulkShipment shipment) {
        BigDecimal amount = BigDecimal.ZERO;
        if (shipment.getSettledAmount() != null) {
            amount = amount.add(shipment.getSettledAmount());
        }
        if (shipment.getTotalFeeAmount() != null) {
            amount = amount.add(shipment.getTotalFeeAmount());
        }
        return amount;
    }

    /**
     * 成本提交后自动创建对开记录（如果满足条件）
     */
    @Transactional(rollbackFor = Exception.class)
    public void autoCreateIfNeeded(BulkShipment shipment) {
        if (repository.existsByShipmentId(shipment.getId())) {
            return;
        }
        if (!canCreateCounterpart(shipment)) {
            return;
        }
        create(shipment.getId());
    }

    /**
     * 成本撤销前检查并删除草稿对开记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void checkAndDeleteDraftCounterpart(BulkShipment shipment) {
        var counterpart = repository.findByShipmentId(shipment.getId()).orElse(null);
        if (counterpart == null) {
            return;
        }
        AssertionUtils.must(counterpart.canDelete(), 
            "出货单 " + (shipment.getNo() != null ? shipment.getNo().toString() : shipment.getId()) + " 已存在生效的对开记录，请先撤销对开");
        repository.delete(counterpart);
    }

    // 规则：出货工厂为国内工厂 + 已结算 + 已做成本 + 加工合同币种为CNY，方可创建对开记录
    private boolean canCreateCounterpart(BulkShipment shipment) {
        if (shipment.getOutboundFactory() == null || Boolean.TRUE.equals(shipment.getOutboundFactory().getIsOversea())) {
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
        if (!"CNY".equals(schedule.getContract().getPaymentCurrency())) {
            return false;
        }
        return true;
    }
}