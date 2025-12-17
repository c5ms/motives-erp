package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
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
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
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

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrder save(MaterialPurchaseOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(materialPurchaseOrderRepository::require)
            .orElseGet(MaterialPurchaseOrder::new);

        var supplier = supplierRepository.require(dto.getSupplierId());
        order.setSupplier(supplier);
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setStyleNo(dto.getStyleNo());

        if (dto.getCustomerId() != null) {
            var customer = customerRepository.require(dto.getCustomerId());
            order.setCustomer(customer);
        } else {
            order.setCustomer(null);
        }

        if (dto.getCompanyProfileId() != null) {
            var companyProfile = companyProfileRepository.require(dto.getCompanyProfileId());
            order.setCompanyProfile(companyProfile);
        } else {
            order.setCompanyProfile(null);
        }

        order.setTaxRate(dto.getTaxRate());
        order.setCustomContractNo(dto.getCustomContractNo());
        order.setCurrency(dto.getCurrency());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setPurchaseType(dto.getPurchaseType());
        order.setMaterialCategory(dto.getMaterialCategory());
        order.setPurpose(dto.getPurpose());
        order.setRemark(dto.getRemark());
        order.setSigningPlace(dto.getSigningPlace());

        if (dto.getClauseId() != null) {
            var clause = clauseRepository.require(dto.getClauseId());
            order.setClause(clause);
        } else {
            order.setClause(null);
        }

        order.setClauseContent(dto.getClauseContent());

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.PURCHASE_ORDER));
            order.setStatus(MaterialPurchaseOrderStatus.DRAFT);
            order.setContractStatus(MaterialPurchaseContractStatus.DRAFT);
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
        order.submit();
        return materialPurchaseOrderRepository.save(order);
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
    public List<MaterialPurchaseDetail> saveDetails(Long itemId, List<MaterialPurchaseDetailDto> detailDtos) {
        // 校验参数
        AssertionUtils.must(itemId != null && detailDtos != null, MaterialPurchaseDetail.INVALID_PARAMS);

        var item = materialPurchaseItemRepository.require(itemId);

        // 初始化 details 集合防止空指针
        item.setDetails(Optional.ofNullable(item.getDetails()).orElseGet(ArrayList::new));

        var saved = new ArrayList<MaterialPurchaseDetail>();

        // 提取所有 materialId 和 supplierMaterialId 进行批量查询
        assert detailDtos != null;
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
            saved.add(detail);
        }

        // 根据明细计算并更新采购项目的采购数量、含税总金额、不含税总金额、税额
        var order = item.getMaterialPurchaseOrder();
        if (order != null && order.getTaxRate() != null) {
            item.calculateFromDetails(order.getTaxRate());
        }

        materialPurchaseItemRepository.save(item); // 最后再保存主实体
        return saved;
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteDetails(List<Long> detailIds) {
        var details = materialPurchaseDetailRepository.findAllById(detailIds);
        materialPurchaseDetailRepository.deleteAll(details);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseDetail> listDetails(Long itemId) {
        var item = materialPurchaseItemRepository.require(itemId);
        return item.getDetails();
    }

    @Transactional(readOnly = true)
    public List<MaterialPlan> listAvailableMaterialPlans(Long orderId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        if (order == null) {
            return List.of();
        }
        var filter = MaterialPlanFilter.builder()
            .customerId(order.getCustomer().getId())
            .styleNo(order.getStyleNo())
            .materialCategory(order.getMaterialCategory())
            .status(MaterialPlanStatus.PENDING)
            .build();
        return materialPlanRepository.query(filter, Sort.by(Sort.Direction.DESC, "id"));

    }
}

