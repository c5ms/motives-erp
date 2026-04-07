package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptItemConverter;
import com.motiveschina.erp.application.converter.ProductionMaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemAddRequest;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseReceiptQuery;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.manager.StockManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntryRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementFeeRepository;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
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
public class MaterialPurchaseReceiptService {

    private final PurchaseManager purchaseManager;
    private final ProductionManager productionManager;
    private final StockManager stockManager;

    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialPurchaseSettlementFeeRepository materialPurchaseSettlementFeeRepository;
    private final FactoryRepository factoryRepository;

    private final MaterialPurchaseReceiptConverter materialPurchaseReceiptConverter;
    private final MaterialPurchaseReceiptItemConverter itemConverter;
    private final ProductionMaterialRequestConverter productionMaterialRequestConverter;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseReceiptDto> query(MaterialPurchaseReceiptQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseReceipt.class)
            .and(Objects.nonNull(query.getNo()), (root, q, b) -> b.equal(root.get(MaterialPurchaseReceipt.Fields.no), query.getNo().toString()))
            .and(StringUtils.isNotBlank(query.getKeyword()), (root, q, b) -> {
                var supplierJoin = root.join(MaterialPurchaseReceipt.Fields.supplier, JoinType.LEFT);
                return b.or(
                    b.like(root.get(MaterialPurchaseReceipt.Fields.no).as(String.class), "%" + query.getKeyword() + "%"),
                    b.like(supplierJoin.get("shortName"), "%" + query.getKeyword() + "%")
                );
            })
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchaseReceipt.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getIsSettled()), (root, q, b) -> b.equal(root.get(MaterialPurchaseReceipt.Fields.isSettled), query.getIsSettled()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = Objects.requireNonNull(q).subquery(Long.class);
                var subRoot = sub.from(com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract.class);
                sub.select(subRoot.get("id"));
                sub.where(b.like(subRoot.get("bulkOrderNo"), "%" + query.getBulkOrderNo().trim() + "%"));
                return root.get(MaterialPurchaseReceipt.Fields.contract).get("id").in(sub);
            })
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> {
                var sub = Objects.requireNonNull(q).subquery(Long.class);
                var subRoot = sub.from(com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("style").get("id"), query.getStyleId()));
                return root.get(MaterialPurchaseReceipt.Fields.contract).get("id").in(sub);
            })
            .getSpec();
        return materialPurchaseReceiptRepository.findAll(spec, pageable).map(materialPurchaseReceiptConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseReceiptDto> search(String keyword, Pageable pageable) {
        Specifications<MaterialPurchaseReceipt> spec = Specifications.query(MaterialPurchaseReceipt.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.equal(root.get(MaterialPurchaseReceipt.Fields.no), keyword)
            ));
        return materialPurchaseReceiptRepository.findAll(spec.getSpec(), pageable).map(materialPurchaseReceiptConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto save(MaterialPurchaseReceiptDto dto) {
        var receipt = Optional.ofNullable(dto.getId())
            .map(materialPurchaseReceiptRepository::require)
            .orElseGet(MaterialPurchaseReceipt::new);

        if (receipt.isNew()) {
            AssertionUtils.must(dto.getContractNo() != null, "创建收料单时必须指定合同编号");
            receipt.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT));

            var contract = materialPurchaseContractRepository.findByNo(dto.getContractNo()).orElseThrow(() -> BusinessException.of("采购合同不存在: " + dto.getContractNo()));
            AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.EFFECTIVE, "只有已生效状态的合同可收料");

            receipt.setContract(contract);
            receipt.setSupplier(contract.getSupplier());
            receipt.setMaterialCategory(contract.getMaterialCategory());
            receipt.setCustomer(contract.getCustomer());
            receipt.setPurpose(contract.getPurpose());
        }

        receipt.setReceiver(dto.getReceiver());
        receipt.setBatchDate(dto.getBatchDate() != null ? dto.getBatchDate() : LocalDate.now());
        receipt.setRemark(dto.getRemark());

        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = materialPurchaseReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT || receipt.getStatus() == MaterialPurchaseReceiptStatus.CANCELED, "只有草稿或撤销状态的收料单可以删除");
        if (receipt.getItems() != null && !receipt.getItems().isEmpty()) {
            var itemIds = receipt.getItems().stream().map(AbstractDomainRoot::getId).filter(Objects::nonNull).toList();
            AssertionUtils.must(!materialPurchaseShipmentRepository.existsByReceiptItem_IdIn(itemIds), "收料条目已关联出运单，不可删除");
        }
        materialPurchaseReceiptRepository.delete(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto submit(Long id) {
        var receipt = materialPurchaseReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT || receipt.getStatus() == MaterialPurchaseReceiptStatus.CANCELED, "收料单状态无效");
        AssertionUtils.must(receipt.getSupplier() != null, "收料单必须指定供应商");
        AssertionUtils.must(receipt.getMaterialCategory() != null, "收料单必须指定物料类别");
        AssertionUtils.must(receipt.getItems() != null && !receipt.getItems().isEmpty(), "收料单必须有明细");
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getExpectedQty() != null && item.getExpectedQty().compareTo(BigDecimal.ZERO) > 0), "预计数量必须大于 0");
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getReceiveQty() != null && item.getReceiveQty().compareTo(BigDecimal.ZERO) > 0), "每个收料批次的入库数量必须大于0");
        for (var item : receipt.getItems()) {
            if (item.getContractEntry() != null && item.getContractEntry().isPrepareMaterial()) {
                AssertionUtils.must(item.getReceiveFactory() != null, "备料物料必须指定收料工厂");
            } else {
                AssertionUtils.must(item.getProductionMaterialRequest() != null, "大货物料必须关联产线需求");
            }
        }
        receipt.setStatus(MaterialPurchaseReceiptStatus.EFFECTIVE);
        materialPurchaseReceiptRepository.saveAndFlush(receipt);

        purchaseManager.refreshContractReceiptTotals(receipt.getContract());
        stockManager.confirmMaterialPurchaseReceipt(receipt);
        productionManager.confirmMaterialPurchaseReceipt(receipt);
        return materialPurchaseReceiptConverter.toDto(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto revoke(Long id) {
        var receipt = materialPurchaseReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE, "收料单状态无效");
        if (receipt.getItems() != null && !receipt.getItems().isEmpty()) {
            var itemIds = receipt.getItems().stream().map(AbstractDomainRoot::getId).filter(Objects::nonNull).toList();
            AssertionUtils.must(!materialPurchaseShipmentRepository.existsByReceiptItem_IdIn(itemIds), "收料条目已关联出运单，不可撤销");
        }

        if (receipt.getSettlement() != null) {
            var settlement = receipt.getSettlement();
            AssertionUtils.must(settlement.getStatus() != MaterialPurchaseSettlementStatus.EFFECTIVE, "结算单已生效，不可撤销收料单");
            receipt.setSettlement(null);
            for (var item : receipt.getItems()) {
                item.setSettlement(null);
                item.setSettledQty(null);
                item.setSettledUnitPrice(null);
                item.setSettledAmount(null);
                item.setSettlementRemark(null);
            }
        }

        receipt.setStatus(MaterialPurchaseReceiptStatus.CANCELED);
        materialPurchaseReceiptRepository.saveAndFlush(receipt);
        purchaseManager.refreshContractReceiptTotals(receipt.getContract());
        stockManager.cancelMaterialPurchaseReceipt(receipt);
        productionManager.cancelMaterialPurchaseReceipt(receipt);

        return materialPurchaseReceiptConverter.toDto(receipt);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseContractEntryDto> listAvailableContractEntries(Long receiptId) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        var contractId = receipt.getContract().getId();
        var allEntries = materialPurchaseContractEntryRepository.findByContractId(contractId);
        return allEntries.stream()
            .map(materialPurchaseReceiptConverter::toContractEntryDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto addItems(Long receiptId, Long contractEntryId, List<MaterialPurchaseReceiptItemAddRequest> requests) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        var contractEntry = materialPurchaseContractEntryRepository.require(contractEntryId);
        var contractUnitPrice = contractEntry.getContractUnitPrice() != null ? contractEntry.getContractUnitPrice() : BigDecimal.ZERO;

        for (var request : requests) {
            var productionMaterialRequest = productionMaterialRequestRepository.require(request.getProductionMaterialRequestId(), "生产物料需求不存在");

            var item = new MaterialPurchaseReceiptItem();
            item.setReceipt(receipt);
            item.setContractEntry(contractEntry);
            item.setMaterial(contractEntry.getMaterial());
            item.setSupplier(contractEntry.getSupplier());
            item.setProductionMaterialRequest(productionMaterialRequest);
            item.setProductionSchedule(productionMaterialRequest.getSchedule());
            item.setReceiveFactory(productionMaterialRequest.getFactory());
            item.setCustomer(productionMaterialRequest.getCustomer());
            item.setStyle(productionMaterialRequest.getStyle());
            item.setBulkOrder(productionMaterialRequest.getBulkOrder());

            var dispatchQty = request.getDispatchQty() != null ? request.getDispatchQty() : BigDecimal.ZERO;
            item.setExpectedQty(dispatchQty);
            item.setDispatchQty(dispatchQty);
            item.setContractUnitPrice(contractUnitPrice);
            item.setSettledQty(dispatchQty);
            item.setSettledUnitPrice(contractUnitPrice);
            item.setSettledAmount(NumberUtil.mul(dispatchQty, contractUnitPrice));

            receipt.getItems().add(item);
        }

        var saved = materialPurchaseReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getContract());
        return materialPurchaseReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto addItem(Long receiptId, Long contractEntryId, Long productionMaterialRequestId, BigDecimal dispatchQty) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        var contractEntry = materialPurchaseContractEntryRepository.require(contractEntryId);
        var request = productionMaterialRequestRepository.require(productionMaterialRequestId, "生产物料需求不存在");
        
        var item = new MaterialPurchaseReceiptItem();
        item.setReceipt(receipt);
        item.setContractEntry(contractEntry);
        item.setMaterial(contractEntry.getMaterial());
        item.setSupplier(contractEntry.getSupplier());
        item.setProductionMaterialRequest(request);
        item.setProductionSchedule(request.getSchedule());
        item.setReceiveFactory(request.getFactory());
        item.setCustomer(request.getCustomer());
        item.setStyle(request.getStyle());
        item.setBulkOrder(request.getBulkOrder());

        var expectedQty = dispatchQty != null ? dispatchQty : NumberUtil.sub(contractEntry.getPurchaseQty(), contractEntry.getSettledQty());
        var contractUnitPrice = contractEntry.getContractUnitPrice() != null ? contractEntry.getContractUnitPrice() : BigDecimal.ZERO;

        item.setExpectedQty(expectedQty);
        item.setDispatchQty(expectedQty);
        item.setContractUnitPrice(contractUnitPrice);
        item.setSettledQty(expectedQty);
        item.setSettledUnitPrice(contractUnitPrice);
        item.setSettledAmount(NumberUtil.mul(expectedQty, contractUnitPrice));

        receipt.getItems().add(item);
        var saved = materialPurchaseReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getContract());
        return materialPurchaseReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto addItemForPrepareMaterial(Long receiptId, Long contractEntryId, Long factoryId, BigDecimal receiveQty) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        var contractEntry = materialPurchaseContractEntryRepository.require(contractEntryId);
        var factory = factoryRepository.require(factoryId, "工厂不存在");
        
        AssertionUtils.must(contractEntry.isPrepareMaterial(), "该合同条目不是备料类型");
        
        var item = new MaterialPurchaseReceiptItem();
        item.setReceipt(receipt);
        item.setContractEntry(contractEntry);
        item.setMaterial(contractEntry.getMaterial());
        item.setSupplier(contractEntry.getSupplier());
        item.setReceiveFactory(factory);
        
        var contractUnitPrice = contractEntry.getContractUnitPrice() != null ? contractEntry.getContractUnitPrice() : BigDecimal.ZERO;
        
        item.setExpectedQty(receiveQty);
        item.setDispatchQty(receiveQty);
        item.setReceiveQty(receiveQty);
        item.setContractUnitPrice(contractUnitPrice);
        item.setSettledQty(receiveQty);
        item.setSettledUnitPrice(contractUnitPrice);
        item.setSettledAmount(NumberUtil.mul(receiveQty, contractUnitPrice));
        
        receipt.getItems().add(item);
        var saved = materialPurchaseReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getContract());
        return materialPurchaseReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto removeItem(Long receiptId, Long itemId) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        AssertionUtils.must(!receipt.getIsSettled(), "收料单已结算，不可移除条目");
        AssertionUtils.must(!materialPurchaseShipmentRepository.existsByReceiptItem_Id(itemId), "收料条目已关联出运单，不可移除");
        materialPurchaseSettlementFeeRepository.deleteByItemId(itemId);
        receipt.removeItem(itemId);
        var saved = materialPurchaseReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getContract());
        return materialPurchaseReceiptConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialPurchaseReceiptItemDto> updateItems(Long receiptId, List<MaterialPurchaseReceiptItemDto> itemDtoList) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        if (CollectionUtils.isEmpty(itemDtoList)) {
            return List.of();
        }
        for (var itemDto : itemDtoList) {
            receipt.findItem(itemDto.getId()).ifPresent(item -> {
                item.setExpectedQty(itemDto.getExpectedQty());
                item.setDispatchQty(itemDto.getDispatchQty());
                item.setReceiveQty(itemDto.getReceiveQty());
                item.setRemark(itemDto.getRemark());
            });
        }
        receipt.getItems().forEach(MaterialPurchaseReceiptItem::tidy);
        var saved = materialPurchaseReceiptRepository.save(receipt);
        purchaseManager.refreshContractReceiptTotals(saved.getContract());
        return saved.getItems().stream()
            .map(itemConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseReceiptDto> getById(Long id) {
        return materialPurchaseReceiptRepository.findById(id).map(materialPurchaseReceiptConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> listAvailableProductionMaterialRequests(Long contractEntryId) {
        var contractEntry = materialPurchaseContractEntryRepository.require(contractEntryId);
        var materialId = contractEntry.getMaterial().getId();
        var contractId = contractEntry.getContract().getId();

        var requests = productionMaterialRequestRepository.findByMaterialIdAndContractId(materialId, contractId);
        return productionMaterialRequestConverter.toDtoList(requests);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto saveDeliveryInfos(Long receiptId, List<MaterialPurchaseReceiptDto.DeliveryInfo> infos) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        receipt.getDeliveryInfos().clear();
        for (var info : infos) {
            var delivery = new MaterialPurchaseReceiptDelivery();
            delivery.setFactoryId(info.getFactoryId());
            delivery.setDeliveryAddress(info.getDeliveryAddress());
            delivery.setDeliveryContact(info.getDeliveryContact());
            delivery.setDeliveryPhone(info.getDeliveryPhone());
            receipt.getDeliveryInfos().add(delivery);
        }
        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }
}