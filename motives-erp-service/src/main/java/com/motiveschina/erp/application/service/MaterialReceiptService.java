package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.converter.ProductionMaterialRequestConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialReceiptQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementStatus;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntryRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialReceiptService {

    private final PurchaseManager purchaseManager;
    private final ProductionManager productionManager;
    private final StockManager stockManager;

    private final PurchaseOrderEntryRepository materialPurchaseContractEntryRepository;
    private final PurchaseOrderRepository materialPurchaseContractRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final PurchaseSettlementFeeRepository purchaseSettlementFeeRepository;
    private final FactoryRepository factoryRepository;

    private final MaterialReceiptConverter materialReceiptConverter;
    private final MaterialBatchConverter itemConverter;
    private final ProductionMaterialRequestConverter productionMaterialRequestConverter;

    @Transactional(readOnly = true)
    public Page<MaterialReceiptDto> query(MaterialReceiptQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialReceipt.class)
            .and(Objects.nonNull(query.getNo()), (root, q, b) -> b.equal(root.get(MaterialReceipt.Fields.no), query.getNo().toString()))
            .and(StringUtils.isNotBlank(query.getKeyword()), (root, q, b) -> {
                var supplierJoin = root.join(MaterialReceipt.Fields.supplier, JoinType.LEFT);
                return b.or(
                    b.like(root.get(MaterialReceipt.Fields.no).as(String.class), "%" + query.getKeyword() + "%"),
                    b.like(supplierJoin.get("shortName"), "%" + query.getKeyword() + "%")
                );
            })
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialReceipt.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getIsSettled()), (root, q, b) -> b.equal(root.get(MaterialReceipt.Fields.isSettled), query.getIsSettled()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = Objects.requireNonNull(q).subquery(Long.class);
                var subRoot = sub.from(PurchaseOrder.class);
                sub.select(subRoot.get("id"));
                sub.where(b.like(subRoot.get("bulkOrderNo"), "%" + query.getBulkOrderNo().trim() + "%"));
                return root.get(MaterialReceipt.Fields.purchaseOrder).get("id").in(sub);
            })
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> {
                var sub = Objects.requireNonNull(q).subquery(Long.class);
                var subRoot = sub.from(PurchaseOrder.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("style").get("id"), query.getStyleId()));
                return root.get(MaterialReceipt.Fields.purchaseOrder).get("id").in(sub);
            })
            .getSpec();
        return materialReceiptRepository.findAll(spec, pageable).map(materialReceiptConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialReceiptDto> search(String keyword, Pageable pageable) {
        Specifications<MaterialReceipt> spec = Specifications.query(MaterialReceipt.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.equal(root.get(MaterialReceipt.Fields.no), keyword)
            ));
        return materialReceiptRepository.findAll(spec.getSpec(), pageable).map(materialReceiptConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto save(MaterialReceiptSaveCommand command) {
        var receipt = Optional.ofNullable(command.getId())
            .map(materialReceiptRepository::require)
            .orElseGet(MaterialReceipt::new);

        if (receipt.isNew()) {
            AssertionUtils.must(command.getOrderNo() != null, "创建收料单时必须指定采购单号");
            receipt.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT));

            var contract = materialPurchaseContractRepository.findByNo(command.getOrderNo()).orElseThrow(() -> BusinessException.of("采购单不存在: " + command.getOrderNo()));
            AssertionUtils.must(contract.getStatus() == PurchaseOrderStatus.EFFECTIVE, "只有已生效状态的采购单可收料");

            receipt.setPurchaseOrder(contract);
            receipt.setSupplier(contract.getSupplier());
            receipt.setMaterialCategory(contract.getMaterialCategory());
            receipt.setCustomer(contract.getCustomer());
            receipt.setCompany(contract.getCompany());
            receipt.setPurpose(contract.getPurpose());
        }

        receipt.setReceiver(command.getReceiver());
        receipt.setBatchDate(command.getBatchDate() != null ? command.getBatchDate() : LocalDate.now());
        receipt.setIsOwnTransport(command.getIsOwnTransport() != null ? command.getIsOwnTransport() : false);
        receipt.setRemark(command.getRemark());

        return materialReceiptConverter.toDto(materialReceiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = materialReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialReceiptStatus.DRAFT || receipt.getStatus() == MaterialReceiptStatus.CANCELED, "只有草稿或撤销状态的收料单可以删除");
        if (receipt.getItems() != null && !receipt.getItems().isEmpty()) {
            var usedItem = receipt.getItems().stream().filter(item -> item.getMaterialShipment() != null).findFirst();
            AssertionUtils.must(usedItem.isEmpty(), "物料批次已关联出运委托，不可删除");
        }
        materialReceiptRepository.delete(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto submit(Long id) {
        var receipt = materialReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialReceiptStatus.DRAFT || receipt.getStatus() == MaterialReceiptStatus.CANCELED, "收料单状态无效");
        AssertionUtils.must(receipt.getSupplier() != null, "收料单必须指定供应商");
        AssertionUtils.must(receipt.getMaterialCategory() != null, "收料单必须指定物料类别");
        AssertionUtils.must(receipt.getItems() != null && !receipt.getItems().isEmpty(), "收料单必须有明细");
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getExpectedQty() != null && item.getExpectedQty().compareTo(BigDecimal.ZERO) > 0), "预计数量必须大于 0");
        for (var item : receipt.getItems()) {
            if (item.getPurchaseOrderEntry() != null && item.getPurchaseOrderEntry().isPrepareMaterial()) {
                AssertionUtils.must(item.getReceiveFactory() != null, "备料物料必须指定收料工厂");
            } else {
                AssertionUtils.must(item.getProductionMaterialRequest() != null, "大货物料必须关联产线需求");
            }
        }
        // 设置出运状态
        var isOwnTransport = Boolean.TRUE.equals(receipt.getIsOwnTransport());
        for (var item : receipt.getItems()) {
            item.setShipmentStatus(isOwnTransport ? CompleteStatus.PENDING : CompleteStatus.NA);
        }
        receipt.calculateShipmentStatus();
        receipt.setStatus(MaterialReceiptStatus.EFFECTIVE);
        materialReceiptRepository.saveAndFlush(receipt);
        // 注意：不调用 stockManager.confirmMaterialReceipt，提交时不生成库存
        purchaseManager.refreshContractReceiptTotals(receipt.getPurchaseOrder());

        return materialReceiptConverter.toDto(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto receive(Long id) {
        var receipt = materialReceiptRepository.require(id);
        // 规则：只有草稿或已生效状态可以收料
        AssertionUtils.must(receipt.getStatus() == MaterialReceiptStatus.DRAFT || receipt.getStatus() == MaterialReceiptStatus.EFFECTIVE, "收料单状态无效");
        // 规则：每个收料批次的入库数量必须大于 0
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getReceiveQty() != null && item.getReceiveQty().compareTo(BigDecimal.ZERO) > 0), "每个收料批次的入库数量必须大于 0");
        // 规则：我司运输必须已出运完成
        if (Boolean.TRUE.equals(receipt.getIsOwnTransport())) {
            AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getShipmentStatus() == CompleteStatus.COMPLETED), "我司运输必须所有批次已出运完成");
        }
        // 供应商出运设置 NA 状态（如果从 DRAFT 直接收料）
        if (!Boolean.TRUE.equals(receipt.getIsOwnTransport())
            && receipt.getStatus() == MaterialReceiptStatus.DRAFT) {
            for (var item : receipt.getItems()) {
                item.setShipmentStatus(CompleteStatus.NA);
            }
        }
        receipt.calculateShipmentStatus();
        receipt.setReceiveStatus(MaterialReceiptReceiveStatus.RECEIVED);
        materialReceiptRepository.saveAndFlush(receipt);
        // 规则：收料时生成库存
        stockManager.confirmMaterialReceipt(receipt);
        // 同步产线需求已收料数量
        productionManager.syncMaterialRequestReceivedQty(receipt);
        // 刷新采购单收料汇总
        purchaseManager.refreshContractReceiptTotals(receipt.getPurchaseOrder());
        return materialReceiptConverter.toDto(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto revoke(Long id) {
        var receipt = materialReceiptRepository.require(id);

        // 规则：已入库先撤销入库
        if (receipt.getReceiveStatus() == MaterialReceiptReceiveStatus.RECEIVED) {
            AssertionUtils.mustNull(receipt.getPurchaseSettlement(), "收料单已结算，不可撤销");
            stockManager.cancelMaterialReceipt(receipt);
            receipt.setReceiveStatus(MaterialReceiptReceiveStatus.PENDING);
        } else if (receipt.getStatus() == MaterialReceiptStatus.EFFECTIVE) {
            // 规则：出运中的批次禁止撤销
            AssertionUtils.must(receipt.getItems().stream().noneMatch(item -> Objects.nonNull(item.getMaterialShipment())), "物料批次已出运，不可撤销");
            receipt.setStatus(MaterialReceiptStatus.CANCELED);
        } else {
            AssertionUtils.must(false, "收料单状态无效，不可撤销");
        }

        materialReceiptRepository.saveAndFlush(receipt);
        purchaseManager.refreshContractReceiptTotals(receipt.getPurchaseOrder());
        productionManager.syncMaterialRequestReceivedQty(receipt);

        return materialReceiptConverter.toDto(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto addBatch(MaterialBatchAddCommand command) {
        var receipt = materialReceiptRepository.require(command.getReceiptId());
        var purchaseOrderEntry = materialPurchaseContractEntryRepository.require(command.getPurchaseOrderEntryId());
        var contractUnitPrice = purchaseOrderEntry.getContractUnitPrice() != null ? purchaseOrderEntry.getContractUnitPrice() : BigDecimal.ZERO;

        for (var item : command.getItems()) {
            var productionMaterialRequest = productionMaterialRequestRepository.require(item.getProductionMaterialRequestId(), "生产物料需求不存在");

            var batch = new MaterialBatch();
            batch.setMaterialReceipt(receipt);
            batch.setPurchaseOrderEntry(purchaseOrderEntry);
            batch.setProductionMaterialRequest(productionMaterialRequest);
            batch.setVasBom(productionMaterialRequest.getVasBom());
            batch.setVasBomItem(productionMaterialRequest.getVasBomItem());
            batch.setBulkBom(productionMaterialRequest.getBulkBom());
            batch.setBulkMaterial(productionMaterialRequest.getBulkMaterial());
            batch.setBulkOrder(productionMaterialRequest.getBulkOrder());
            batch.setProductionSchedule(productionMaterialRequest.getProductionSchedule());
            batch.setReceiveFactory(productionMaterialRequest.getFactory());
            batch.setCustomer(productionMaterialRequest.getCustomer());
            batch.setStyle(productionMaterialRequest.getStyle());
            batch.setMaterial(productionMaterialRequest.getMaterial());
            batch.setSupplier(productionMaterialRequest.getSupplier());
            batch.setCompany(purchaseOrderEntry.getPurchaseOrder().getCompany());

            var dispatchQty = item.getDispatchQty() != null ? item.getDispatchQty() : BigDecimal.ZERO;
            batch.setExpectedQty(dispatchQty);
            batch.setDispatchQty(dispatchQty);
            // 公式：基本单位单价 = 采购单位单价 / 换算率
            var conversionRate = productionMaterialRequest.getMaterial().getConversionRate();
            // 规则：换算率为空或0时，使用默认值1（不换算）
            if (conversionRate == null || conversionRate.compareTo(BigDecimal.ZERO) == 0) {
                conversionRate = BigDecimal.ONE;
            }
            var baseUnitPrice = NumberUtil.div(contractUnitPrice, conversionRate);
            batch.setContractUnitPrice(baseUnitPrice);
            batch.setSettledQty(dispatchQty);
            batch.setSettledUnitPrice(baseUnitPrice);
            // 公式：结算金额 = 发料数量 × 基本单位单价
            batch.setSettledAmount(NumberUtil.mul(dispatchQty, baseUnitPrice));

            receipt.getItems().add(batch);
        }

        var saved = materialReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getPurchaseOrder());
        return materialReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto addPrepareBatch(MaterialPrepareBatchAddCommand command) {
        var receipt = materialReceiptRepository.require(command.getReceiptId());
        var purchaseOrderEntry = materialPurchaseContractEntryRepository.require(command.getPurchaseOrderEntryId());
        var factory = factoryRepository.require(command.getFactoryId(), "工厂不存在");

        AssertionUtils.must(purchaseOrderEntry.isPrepareMaterial(), "该采购单条目不是备料类型");

        var batch = new MaterialBatch();
        batch.setMaterialReceipt(receipt);
        batch.setPurchaseOrderEntry(purchaseOrderEntry);
        batch.setMaterial(purchaseOrderEntry.getMaterial());
        batch.setSupplier(purchaseOrderEntry.getSupplier());
        batch.setReceiveFactory(factory);
        batch.setCompany(purchaseOrderEntry.getPurchaseOrder().getCompany());

        var contractUnitPrice = purchaseOrderEntry.getContractUnitPrice() != null ? purchaseOrderEntry.getContractUnitPrice() : BigDecimal.ZERO;

        batch.setExpectedQty(command.getReceiveQty());
        batch.setDispatchQty(command.getReceiveQty());
        batch.setReceiveQty(command.getReceiveQty());
        // 公式：基本单位单价 = 采购单位单价 / 换算率
        var conversionRate = purchaseOrderEntry.getMaterial().getConversionRate();
        // 规则：换算率为空或0时，使用默认值1（不换算）
        if (conversionRate == null || conversionRate.compareTo(BigDecimal.ZERO) == 0) {
            conversionRate = BigDecimal.ONE;
        }
        var baseUnitPrice = NumberUtil.div(contractUnitPrice, conversionRate);
        batch.setContractUnitPrice(baseUnitPrice);
        batch.setSettledQty(command.getReceiveQty());
        batch.setSettledUnitPrice(baseUnitPrice);
        // 公式：结算金额 = 收料数量 × 基本单位单价
        batch.setSettledAmount(NumberUtil.mul(command.getReceiveQty(), baseUnitPrice));

        receipt.getItems().add(batch);
        var saved = materialReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getPurchaseOrder());
        return materialReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto removeBatch(Long receiptId, Long batchId) {
        var receipt = materialReceiptRepository.require(receiptId);
        AssertionUtils.must(!receipt.getIsSettled(), "收料单已结算，不可移除条目");
        AssertionUtils.must(!materialShipmentRepository.existsByMaterialBatch_Id(batchId), "物料批次已关联出运单，不可移除");
        purchaseSettlementFeeRepository.deleteByMaterialBatch_Id(batchId);
        receipt.removeItem(batchId);
        var saved = materialReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getPurchaseOrder());
        return materialReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialBatchDto> updateBatches(MaterialBatchUpdateCommand command) {
        var receipt = materialReceiptRepository.require(command.getReceiptId());
        if (CollectionUtils.isEmpty(command.getItems())) {
            return List.of();
        }
        for (var item : command.getItems()) {
            receipt.findItem(item.getId()).ifPresent(batch -> {
                batch.setExpectedQty(item.getExpectedQty());
                batch.setDispatchQty(item.getDispatchQty());
                batch.setReceiveQty(item.getReceiveQty());
                batch.setRemark(item.getRemark());
            });
        }
        receipt.getItems().forEach(MaterialBatch::tidy);
        var saved = materialReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getPurchaseOrder());
        return saved.getItems().stream()
            .map(itemConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<MaterialReceiptDto> getById(Long id) {
        return materialReceiptRepository.findById(id).map(materialReceiptConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> listAvailableProductionMaterialRequests(Long purchaseOrderEntryId) {
        var schedules = materialPurchaseScheduleRepository.findByPurchaseOrderEntryId(purchaseOrderEntryId);

        var bulkMaterialIds = schedules.stream()
            .map(s -> s.getBulkMaterial().getId())
            .distinct()
            .toList();

        var bulkOrderIds = schedules.stream()
            .map(s -> s.getBulkOrder().getId())
            .distinct()
            .toList();

        if (bulkMaterialIds.isEmpty() || bulkOrderIds.isEmpty()) {
            return List.of();
        }

        var requests = productionMaterialRequestRepository.findByBulkMaterialIdInAndBulkOrderIds(
            bulkMaterialIds, bulkOrderIds);
        return productionMaterialRequestConverter.toDtoList(requests);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceiptDto saveDeliveryInfos(MaterialReceiptDeliverySaveCommand command) {
        var receipt = materialReceiptRepository.require(command.getReceiptId());
        receipt.getDeliveryInfos().clear();
        for (var info : command.getDeliveryInfos()) {
            var delivery = new MaterialReceiptDelivery();
            delivery.setFactoryId(info.getFactoryId());
            delivery.setDeliveryAddress(info.getDeliveryAddress());
            delivery.setDeliveryContact(info.getDeliveryContact());
            delivery.setDeliveryPhone(info.getDeliveryPhone());
            receipt.getDeliveryInfos().add(delivery);
        }
        return materialReceiptConverter.toDto(materialReceiptRepository.save(receipt));
    }
}
