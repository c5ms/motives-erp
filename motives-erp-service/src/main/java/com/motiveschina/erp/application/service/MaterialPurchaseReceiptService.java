package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseScheduleConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseReceiptQuery;
import com.motiveschina.erp.application.service.manager.StockManager;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.core.action.ActionManager;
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
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseReceiptService {

    private final FactoryRepository factoryRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;

    private final StockManager stockManager;
    private final PurchaseManager purchaseManager;

    private final MaterialPurchaseReceiptConverter materialPurchaseReceiptConverter;
    private final MaterialPurchaseScheduleConverter materialPurchaseScheduleConverter;
    private final ActionManager actionManager;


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
            .and(Objects.nonNull(query.getReceiveDateStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(MaterialPurchaseReceipt.Fields.receiveDate), query.getReceiveDateStart()))
            .and(Objects.nonNull(query.getReceiveDateEnd()), (root, q, b) -> b.lessThanOrEqualTo(root.get(MaterialPurchaseReceipt.Fields.receiveDate), query.getReceiveDateEnd()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchaseReceipt.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseReceipt.Fields.supplier).get("id"), query.getSupplierId()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract.class);
                sub.select(subRoot.get("id"));
                sub.where(b.like(subRoot.get("bulkOrderNo"), "%" + query.getBulkOrderNo().trim() + "%"));
                return root.get("contractId").in(sub);
            })
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("style").get("id"), query.getStyleId()));
                return root.get("contractId").in(sub);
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
            .orElseGet(() -> MaterialPurchaseReceipt.create(dto.getReceiveDate()));

        if (receipt.isNew()) {
            AssertionUtils.must(dto.getContractNo() != null, "创建收料单时必须指定合同编号");
            receipt.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT));

            // 检查合同状态权限
            var contract = materialPurchaseContractRepository.findByNo(dto.getContractNo()).orElseThrow(() -> BusinessException.of("采购合同不存在: " + dto.getContractNo()));
            AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.EFFECTIVE, "只有已生效状态的合同可收料");

            receipt.setContractId(contract.getId());
            receipt.setSupplier(contract.getSupplier());
            receipt.setMaterialCategory(contract.getMaterialCategory());
        }

        receipt.setReceiveDate(dto.getReceiveDate());
        receipt.setReceiver(dto.getReceiver());
        receipt.setRemark(dto.getRemark());

        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = materialPurchaseReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT || receipt.getStatus() == MaterialPurchaseReceiptStatus.CANCELED, "只有草稿或撤销状态的收料单可以删除");
        materialPurchaseReceiptRepository.delete(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto submit(Long id) {
        var receipt = materialPurchaseReceiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT || receipt.getStatus() == MaterialPurchaseReceiptStatus.CANCELED, "收料单状态无效");
        AssertionUtils.must(receipt.getReceiveDate() != null, "收料单必须指定收料日期");
        AssertionUtils.must(receipt.getSupplier() != null, "收料单必须指定供应商");
        AssertionUtils.must(receipt.getMaterialCategory() != null, "收料单必须指定物料类别");
        AssertionUtils.must(receipt.getItems() != null && !receipt.getItems().isEmpty(), "收料单必须有明细");
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getReceiveFactory() != null), "提交收料时每条明细必须指定收料工厂");
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getReceiveQty().compareTo(BigDecimal.ZERO) > 0), "收料数量必须大于0");
        AssertionUtils.must(receipt.getItems().stream().allMatch(item -> item.getBookQty() != null && item.getBookQty().compareTo(BigDecimal.ZERO) >= 0), "记账数量不能为负");
        receipt.setStatus(MaterialPurchaseReceiptStatus.EFFECTIVE);
        stockManager.confirmMaterialPurchaseReceipt(receipt);
        purchaseManager.materialPurchaseReceive(receipt);
        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto revoke(Long id) {
        var receipt = materialPurchaseReceiptRepository.require(id);
        AssertionUtils.must(!materialPurchaseReturnRepository.existsByReceiptId(receipt.getId()), "该收料单已存在退料单，不允许撤销");
        AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE, "收料单状态无效");
        receipt.setStatus(MaterialPurchaseReceiptStatus.CANCELED);
        materialPurchaseReceiptRepository.save(receipt);

        stockManager.cancelMaterialPurchaseReceipt(receipt);
        purchaseManager.materialPurchaseReceive(receipt);

        return materialPurchaseReceiptConverter.toDto(receipt);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> listAvailablePurchase(Long receiptId) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        var contractId = receipt.getContractId();
        var spec = Specifications.query(MaterialPurchaseSchedule.class)
            .and(Objects.nonNull(contractId), (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("contract").get("id"), contractId))
            .getSpec();
        return materialPurchaseScheduleRepository.findAll(spec)
            .stream()
            .map(materialPurchaseScheduleConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto addItemsFromPurchases(Long receiptId, List<Long> purchaseIds) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        var purchaseSchedules = materialPurchaseScheduleRepository.findAllById(purchaseIds);
        receipt.addItems(purchaseSchedules);
        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto removeItem(Long receiptId, Long itemId) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        receipt.removeItem(itemId);
        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReceiptDto updateItems(Long receiptId, List<MaterialPurchaseReceiptItemDto> itemDtos) {
        var receipt = materialPurchaseReceiptRepository.require(receiptId);
        if (!CollectionUtils.isEmpty(itemDtos)) {
            for (var itemDto : itemDtos) {
                if (itemDto.getId() == null) {
                    continue;
                }
                receipt.getItems().stream()
                    .filter(item -> Objects.equals(item.getId(), itemDto.getId()))
                    .findFirst()
                    .ifPresent(item -> {
                        if (itemDto.getReceiveQty() != null) {
                            item.setReceiveQty(itemDto.getReceiveQty());
                        }
                        if (itemDto.getBookQty() != null) {
                            item.setBookQty(itemDto.getBookQty());
                        }
                        if (itemDto.getRemark() != null) {
                            item.setRemark(itemDto.getRemark());
                        }
                        if (itemDto.getIsFinal() != null) {
                            item.setFinal(itemDto.getIsFinal());
                        }
                        if (itemDto.getReceiveFactoryId() != null) {
                            item.setReceiveFactory(factoryRepository.require(itemDto.getReceiveFactoryId()));
                        }
                    });
            }
        }
        receipt.getItems().forEach(MaterialPurchaseReceiptItem::tidy);
        return materialPurchaseReceiptConverter.toDto(materialPurchaseReceiptRepository.save(receipt));
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseReceiptDto> getById(Long id) {
        return materialPurchaseReceiptRepository.findById(id).map(materialPurchaseReceiptConverter::toDto);
    }
}
