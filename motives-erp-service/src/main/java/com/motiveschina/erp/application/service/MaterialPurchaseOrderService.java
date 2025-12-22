package com.motiveschina.erp.application.service;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOtherFeeDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseOrderQuery;
import com.motiveschina.erp.application.service.support.FileManager;
import com.motiveschina.erp.application.service.support.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.application.service.support.SettlementManager;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanFilter;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.plan.material.MaterialPlanStatus;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.domain.purchase.event.MaterialPurchaseContractSubmittedEvent;
import com.motiveschina.erp.domain.purchase.event.MaterialPurchaseContractRevokedEvent;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseOrderService {

    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialPurchaseItemRepository materialPurchaseItemRepository;
    private final MaterialPurchaseDetailRepository materialPurchaseDetailRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final MaterialRepository materialRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialPlanManager materialPlanManager;
    private final MaterialPurchaseContractGenerator materialPurchaseContractGenerator;
    private final FileManager fileManager;
    private final SettlementManager settlementManager;
    private final MaterialPurchaseHistoryRepository materialPurchaseHistoryRepository;
    private final MaterialPurchaseOtherFeeRepository materialPurchaseOtherFeeRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrder save(MaterialPurchaseOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(materialPurchaseOrderRepository::require)
            .orElseGet(MaterialPurchaseOrder::new);

        var supplier = supplierRepository.require(dto.getSupplierId());
        order.setSupplier(supplier);
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setStyleNo(dto.getStyleNo());
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setTaxRate(dto.getTaxRate());
        order.setCurrency(dto.getCurrency());
        order.setPurchaseType(dto.getPurchaseType());
        order.setMaterialCategory(dto.getMaterialCategory());
        order.setPurpose(dto.getPurpose());
        order.setRemark(dto.getRemark());

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.PURCHASE_ORDER));
            order.setStatus(MaterialPurchaseOrderStatus.DRAFT);
            order.getMaterialPurchaseContract().setMaterialPurchaseOrder(order);
        }
        if (order.getMaterialPurchaseContract() == null) {
            order.setMaterialPurchaseContract(new MaterialPurchaseContract());
        }
        return materialPurchaseOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = materialPurchaseOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialPurchaseOrderStatus.DRAFT, MaterialPurchaseOrder.INVALID_STATUS);
        materialPurchaseOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrder submit(Long id) {
        var order = materialPurchaseOrderRepository.require(id);
        var otherFees = materialPurchaseOtherFeeRepository.findByOrderId(id);
        var hasUnsubmittedFees = otherFees.stream()
            .anyMatch(fee -> fee.getStatus() == MaterialPurchaseOtherFeeStatus.DRAFT);
        AssertionUtils.mustNot(hasUnsubmittedFees, MaterialPurchaseOrder.HAS_UNSUBMITTED_OTHER_FEES);
        order.submit();
        materialPurchaseOrderRepository.save(order);
        materialPlanManager.syncFulfillment(order);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrder revoke(Long id) {
        var order = materialPurchaseOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialPurchaseOrderStatus.EFFECTIVE, MaterialPurchaseOrder.INVALID_STATUS);
        if (order.getMaterialPurchaseContract() != null && order.getMaterialPurchaseContract().getStatus() == MaterialPurchaseContractStatus.EFFECTIVE) {
            throw new IllegalStateException("已提交合同的物料采购单不能撤销");
        }
        order.revoke();
        materialPurchaseOrderRepository.save(order);
        materialPlanManager.syncFulfillment(order);
        return order;
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseOrder> query(MaterialPurchaseOrderQuery query, Pageable pageable) {
        var filter = MaterialPurchaseOrderFilter.builder()
            .supplierId(query.getSupplierId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .customContractNo(query.getCustomContractNo())
            .status(query.getStatus())
            .contractStatus(query.getContractStatus())
            .purchaseType(query.getPurchaseType())
            .purpose(query.getPurpose())
            .build();
        return materialPurchaseOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialPurchaseItem> saveItems(Long orderId, List<MaterialPurchaseItemDto> itemDtos) {
        var order = materialPurchaseOrderRepository.require(orderId);
        var saved = new ArrayList<MaterialPurchaseItem>();

        // 批量处理items
        var itemsToSave = new ArrayList<MaterialPurchaseItem>();

        for (MaterialPurchaseItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(id -> order.getItems().stream().filter(i -> {
                    assert i.getId() != null;
                    return i.getId().equals(id);
                }).findFirst())
                .orElseGet(() -> createNewItem(order));

            item.setMaterialCategory(dto.getMaterialCategory());
            item.setQuantity(dto.getQuantity());
            item.setMaterialPlanId(Optional.ofNullable(dto.getMaterialPlanId()).orElse(item.getMaterialPlanId()));
            item.setSalesOrderId(Optional.ofNullable(dto.getSalesOrderId()).orElse(item.getSalesOrderId()));

            MaterialPurchaseFee fee = Optional.ofNullable(item.getMaterialPurchaseItemFee())
                .orElseGet(() -> {
                    MaterialPurchaseFee newFee = MaterialPurchaseFee.empty();
                    item.setMaterialPurchaseItemFee(newFee);
                    return newFee;
                });

            Optional.ofNullable(dto.getTotalAmountWithTax()).ifPresent(fee::setTotalAmountWithTax);
            Optional.ofNullable(dto.getTotalAmount()).ifPresent(fee::setTotalAmount);
            Optional.ofNullable(dto.getTaxAmount()).ifPresent(fee::setTaxAmount);

            itemsToSave.add(item);
            saved.add(item);
        }

        // 批量保存items（先保存items以获取ID）
        materialPurchaseItemRepository.saveAll(itemsToSave);
        materialPurchaseOrderRepository.save(order);

        // 保存每个item的details，并自动计算采购数量、含税总金额等
        for (int i = 0; i < itemDtos.size(); i++) {
            MaterialPurchaseItemDto dto = itemDtos.get(i);
            MaterialPurchaseItem item = saved.get(i);

            if (dto.getDetails() != null && !dto.getDetails().isEmpty()) {
                saveDetails(item.getId(), dto.getDetails());
            } else {
                // 如果没有明细，也要重新计算（可能明细被删除了）
                if (order.getTaxRate() != null) {
                    item.calculateFromDetails(order.getTaxRate());
                    materialPurchaseItemRepository.save(item);
                }
            }
        }

        // 重新计算采购单的采购数量和费用
        order.calculateFromItems();
        order.syncFeeToContract();
        materialPurchaseOrderRepository.save(order);

        materialPlanManager.syncFulfillment(order);
        return saved;
    }


    // 提取创建新项的逻辑
    private MaterialPurchaseItem createNewItem(MaterialPurchaseOrder order) {
        var newItem = new MaterialPurchaseItem();
        newItem.setMaterialPurchaseOrder(order);
        order.getItems().add(newItem);
        return newItem;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(List<Long> itemIds) {
        var items = materialPurchaseItemRepository.findAllById(itemIds);
        materialPurchaseItemRepository.deleteAll(items);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseItem> listItems(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        return order.getItems();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveDetails(Long itemId, List<MaterialPurchaseDetailDto> detailDtos) {
        // 校验参数
        AssertionUtils.must(itemId != null && detailDtos != null, MaterialPurchaseDetail.INVALID_PARAMS);

        var item = materialPurchaseItemRepository.require(itemId);

        // 初始化 details 集合防止空指针
        item.setDetails(Optional.ofNullable(item.getDetails()).orElseGet(ArrayList::new));

        // 提取所有 materialId 和 supplierMaterialId 进行批量查询
        if (detailDtos == null) {
            return;
        }
        Set<Long> materialIds = detailDtos.stream()
            .map(MaterialPurchaseDetailDto::getMaterialId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Set<Long> supplierMaterialIds = detailDtos.stream()
            .map(MaterialPurchaseDetailDto::getSupplierMaterialId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, Material> materialMap = materialIds.isEmpty() ? Collections.emptyMap() :
            materialRepository.findAllById(materialIds).stream()
                .collect(Collectors.toMap(Material::getId, Function.identity()));

        Map<Long, SupplierMaterial> supplierMaterialMap = supplierMaterialIds.isEmpty() ? Collections.emptyMap() :
            supplierMaterialRepository.findAllById(supplierMaterialIds).stream()
                .collect(Collectors.toMap(SupplierMaterial::getId, Function.identity()));

        for (MaterialPurchaseDetailDto dto : detailDtos) {
            // 参数校验：quantity 必须 >=0 等
            if (dto.getQuantity() == null || dto.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("采购数量不得为空且必须大于等于零");
            }

            var detail = Optional.ofNullable(dto.getId())
                .flatMap(id -> item.getDetails().stream().filter(d -> {
                    assert d.getId() != null;
                    return d.getId().equals(id);
                }).findFirst())
                .orElseGet(() -> {
                    var newDetail = new MaterialPurchaseDetail();
                    newDetail.setMaterialPurchaseItem(item);
                    item.getDetails().add(newDetail);
                    return newDetail;
                });

            detail.setMaterialRequirementId(dto.getMaterialRequirementId());
            detail.setSalesOrderId(dto.getSalesOrderId());
            detail.setSalesOrderItemId(dto.getSalesOrderItemId());

            // 设置 material
            if (dto.getMaterialId() != null) {
                Material material = materialMap.get(dto.getMaterialId());
                AssertionUtils.must(material != null, MaterialPurchaseDetail.INVALID_PARAMS);
                detail.setMaterial(material);
            } else {
                detail.setMaterial(null);
            }

            // 设置 supplierMaterial
            if (dto.getSupplierMaterialId() != null) {
                SupplierMaterial supplierMaterial = supplierMaterialMap.get(dto.getSupplierMaterialId());
                AssertionUtils.must(supplierMaterial != null, MaterialPurchaseDetail.INVALID_PARAMS);
                detail.setSupplierMaterial(supplierMaterial);
            } else {
                detail.setSupplierMaterial(null);
            }

            detail.setQuantity(dto.getQuantity());
            detail.setPrice(dto.getPrice());

            materialPurchaseDetailRepository.save(detail);
        }

        // 根据明细计算并更新采购项目的采购数量、含税总金额、不含税总金额、税额
        var order = item.getMaterialPurchaseOrder();
        if (order != null && order.getTaxRate() != null) {
            item.calculateFromDetails(order.getTaxRate());
        }

        materialPurchaseItemRepository.save(item); // 最后再保存主实体
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseDetail> listDetails(Long itemId) {
        var item = materialPurchaseItemRepository.require(itemId);
        return item.getDetails();
    }

    @Transactional(readOnly = true)
    public List<MaterialPlan> listAvailableMaterialPlans(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        if (order == null || order.getCustomer() == null) {
            return List.of();
        }
        var filter = MaterialPlanFilter.builder()
            .customerId(order.getCustomer().getId())
            .materialCategory(order.getMaterialCategory())
            .status(MaterialPlanStatus.PENDING)
            .build();
        return materialPlanRepository.query(filter, Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract saveContract(Long orderId, MaterialPurchaseContractDto contractDto) {
        var order = materialPurchaseOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getMaterialPurchaseContract()).orElseGet(() -> {
            var c = new MaterialPurchaseContract();
            c.setMaterialPurchaseOrder(order);
            order.setMaterialPurchaseContract(c);
            return c;
        });

        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT || contract.getStatus() == MaterialPurchaseContractStatus.PENDING, MaterialPurchaseContract.INVALID_STATUS.message("采购合同已提交，不允许修改"));
        if (contract.getStatus() == MaterialPurchaseContractStatus.PENDING) {
            contract.setStatus(MaterialPurchaseContractStatus.DRAFT);
        }

        contract.setCompanyProfile(contractDto.getCompanyProfileId() != null ? companyProfileRepository.require(contractDto.getCompanyProfileId()) : null);
        contract.setClause(contractDto.getClauseId() != null ? clauseRepository.require(contractDto.getClauseId()) : null);
        contract.setClauseContent(contractDto.getClauseContent());
        contract.setCustomContractNo(contractDto.getCustomContractNo());
        contract.setPaymentMethod(contractDto.getPaymentMethod());

        if (contractDto.getSigningPlace() != null) {
            contract.setSigningPlace(contractDto.getSigningPlace());
        } else if (contract.getCompanyProfile() != null && StringUtils.isBlank(contract.getSigningPlace())) {
            var signingLocation = contract.getCompanyProfile().getSigningLocation();
            if (StringUtils.isNotBlank(signingLocation)) {
                contract.setSigningPlace(signingLocation);
            }
        }

        if (order.getMaterialPurchaseOrderFee() != null) {
            var contractFee = contract.getMaterialPurchaseOrderFee();
            if (contractFee == null) {
                contractFee = MaterialPurchaseFee.empty();
                contract.setMaterialPurchaseOrderFee(contractFee);
            }
            contractFee.setTotalAmountWithTax(order.getMaterialPurchaseOrderFee().getTotalAmountWithTax());
            contractFee.setTotalAmount(order.getMaterialPurchaseOrderFee().getTotalAmount());
            contractFee.setTaxAmount(order.getMaterialPurchaseOrderFee().getTaxAmount());
        }
        materialPurchaseOrderRepository.save(order);

        try {
            if (contract.canGenerate()) {
                if (contract.getNo() == null) {
                    contract.setNo(ServiceUtils.nextNo(NoType.PURCHASE_CONTRACT));
                }
                var sysFile = materialPurchaseContractGenerator.generateContract(contract);
                contract.setContractFile(sysFile);
                materialPurchaseOrderRepository.save(order);
            }
        } catch (Exception e) {
            throw new RuntimeException("生成合同文件失败: " + e.getMessage(), e);
        }
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract submitContract(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getMaterialPurchaseContract())
            .orElseThrow(() -> new IllegalArgumentException("加工合同不存在"));
        contract.submit();
        settlementManager.generateSettlement(order);
        materialPurchaseOrderRepository.save(order);

        SpringUtil.publishEvent(MaterialPurchaseContractSubmittedEvent.of(order));

        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract revokeContract(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getMaterialPurchaseContract())
            .orElseThrow(() -> new IllegalArgumentException("采购合同不存在"));
        contract.revoke();
        materialPurchaseOrderRepository.save(order);

        SpringUtil.publishEvent(MaterialPurchaseContractRevokedEvent.of(order));

        return contract;
    }

    /**
     * 重新生成采购合同文件
     *
     * @param orderId 物料采购单ID
     * @return 重新生成后的采购合同
     */
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract regenerateContract(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getMaterialPurchaseContract())
            .orElseThrow(() -> new IllegalArgumentException("采购合同不存在"));
        if (!contract.canGenerate()) {
            throw new IllegalStateException("合同信息不完整，无法生成合同文件");
        }
        if (contract.getNo() == null) {
            contract.setNo(ServiceUtils.nextNo(NoType.PURCHASE_CONTRACT));
        }
        try {
            fileManager.removeFile(contract.getContractFile());
            var sysFile = materialPurchaseContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
            materialPurchaseOrderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("生成合同文件失败: " + e.getMessage(), e);
        }
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOtherFee saveOtherFee(Long orderId, MaterialPurchaseOtherFeeDto dto) {
        var order = materialPurchaseOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getMaterialPurchaseContract())
            .orElseThrow(() -> new IllegalArgumentException("采购合同不存在"));

        var fee = Optional.ofNullable(dto.getId())
            .flatMap(materialPurchaseOtherFeeRepository::findById)
            .orElseGet(() -> {
                var newFee = new MaterialPurchaseOtherFee();
                newFee.setMaterialPurchaseOrder(order);
                newFee.setMaterialPurchaseContract(contract);
                order.getOtherFees().add(newFee);
                contract.getOtherFees().add(newFee);
                return newFee;
            });

        if (fee.getId() == null) {
            fee.setSalesOrderId(dto.getSalesOrderId());
        }
        fee.setFeeType(dto.getFeeType());
        fee.setOtherFee(dto.getOtherFee());
        fee.setOtherFeeDesc(dto.getOtherFeeDesc());

        var savedFee = materialPurchaseOtherFeeRepository.save(fee);
        order.calculateFromItems();
        order.syncFeeToContract();
        materialPurchaseOrderRepository.save(order);
        return savedFee;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOtherFee(Long feeId) {
        var fee = materialPurchaseOtherFeeRepository.require(feeId);
        AssertionUtils.must(fee.getStatus() == MaterialPurchaseOtherFeeStatus.DRAFT, MaterialPurchaseOtherFee.INVALID_STATUS);
        var orderId = fee.getMaterialPurchaseOrder() != null ? fee.getMaterialPurchaseOrder().getId() : null;
        var contract = fee.getMaterialPurchaseContract();

        // 从关联的合同中移除引用，避免 Hibernate 合并已删除的实例
        if (contract != null && contract.getOtherFees() != null) {
            contract.getOtherFees().remove(fee);
        }

        materialPurchaseOtherFeeRepository.delete(fee);
        recalculateOrderFee(orderId);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseOtherFee> listOtherFees(Long orderId) {
        return materialPurchaseOtherFeeRepository.findByOrderId(orderId);
    }

    private void recalculateOrderFee(Long orderId) {
        if (orderId == null) {
            return;
        }
        var order = materialPurchaseOrderRepository.require(orderId);
        var otherFees = materialPurchaseOtherFeeRepository.findByOrderId(orderId);
        order.getOtherFees().clear();
        order.getOtherFees().addAll(otherFees);
        order.calculateFromItems();
        order.syncFeeToContract();
        materialPurchaseOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOtherFee submitOtherFee(Long feeId) {
        var fee = materialPurchaseOtherFeeRepository.require(feeId);
        var orderId = fee.getMaterialPurchaseOrder() != null ? fee.getMaterialPurchaseOrder().getId() : null;
        fee.submit();
        materialPurchaseOtherFeeRepository.save(fee);
        recalculateOrderFee(orderId);
        return fee;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOtherFee revokeOtherFee(Long feeId) {
        var fee = materialPurchaseOtherFeeRepository.require(feeId);
        var orderId = fee.getMaterialPurchaseOrder() != null ? fee.getMaterialPurchaseOrder().getId() : null;
        fee.revoke();
        materialPurchaseOtherFeeRepository.save(fee);
        recalculateOrderFee(orderId);
        return fee;
    }

    @Transactional(readOnly = true)
    public List<Long> listAvailableSalesOrderIds(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        return order.getItems().stream()
            .map(MaterialPurchaseItem::getSalesOrderId)
            .filter(Objects::nonNull)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }
}

