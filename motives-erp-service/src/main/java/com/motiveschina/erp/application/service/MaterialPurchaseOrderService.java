package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseOrderQuery;
import com.motiveschina.erp.application.service.manager.MaterialDemandCalculator;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderItemRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import org.apache.commons.lang3.StringUtils;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseOrderService {

    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final StyleRepository styleRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialPurchaseOrderItemRepository materialPurchaseOrderItemRepository;
    private final MaterialManager materialManager;
    private final MaterialDemandCalculator materialDemandCalculator;
    private final FactoryRepository factoryRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    private final MaterialPurchaseOrderConverter materialPurchaseOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrderDto save(MaterialPurchaseOrderDto dto) {
        var order = Optional.ofNullable(dto.getId()).map(materialPurchaseOrderRepository::require).orElseGet(MaterialPurchaseOrder::new);
        AssertionUtils.must(order.getStatus() == null || order.getStatus() == MaterialPurchaseOrderStatus.DRAFT, "非草稿不可编辑");

        order.setCustomer(customerRepository.require(dto.getCustomerId()));
        order.setStyle(Optional.ofNullable(dto.getStyleId()).map(styleRepository::require).orElse(null));
        order.setCategory(dto.getCategory());
        order.setRemark(dto.getRemark());
        order.setPlanFactory(Optional.ofNullable(dto.getPlanFactoryId()).map(factoryRepository::require).orElse(null));
        order.setPlanEmlHead(Optional.ofNullable(dto.getPlanEmlHeadId()).map(sasNptsEmlHeadRepository::require).orElse(null));

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_ORDER));
            order.setStatus(MaterialPurchaseOrderStatus.DRAFT);
            order.setPurpose(dto.getPurpose());
        }

        return materialPurchaseOrderConverter.toDto(materialPurchaseOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseOrderDto> query(MaterialPurchaseOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseOrder.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseOrder.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchaseOrder.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(MaterialPurchaseSchedule.class);
                sub.select(subRoot.get("purchaseOrder").get("id"));
                sub.where(b.like(subRoot.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return root.get("id").in(sub);
            })
            .getSpec();
        return materialPurchaseOrderRepository.findAll(spec, pageable).map(materialPurchaseOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = materialPurchaseOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialPurchaseOrderStatus.DRAFT, "非草稿不可删除");
        materialPurchaseOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrderDto submit(Long id) {
        var order = materialPurchaseOrderRepository.require(id);
        AssertionUtils.must(!order.getItems().isEmpty(), "采购单不能为空，请添加物料明细");

        // 检查所有明细的物料类型是否与采购单一致
        for (var item : order.getItems()) {
            AssertionUtils.must(item.getMaterial().getCategory() == order.getCategory(), "物料明细中的物料类型与采购单类型不匹配：" + item.getMaterial().getSupplierArticle() + " - " + item.getMaterial().getInvoiceName());
        }

        order.setStatus(MaterialPurchaseOrderStatus.EFFECTIVE);
        materialPurchaseOrderRepository.save(order);

        materialDemandCalculator.calculatePurchaseDemand(order);
        return materialPurchaseOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrderDto revoke(Long id) {
        var order = materialPurchaseOrderRepository.require(id);
        order.setStatus(MaterialPurchaseOrderStatus.DRAFT);
        materialPurchaseOrderRepository.save(order);

        materialDemandCalculator.removePurchaseDemand(order);
        return materialPurchaseOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseOrderItemDto saveItem(Long orderId, MaterialPurchaseOrderItemDto dto) {
        var order = materialPurchaseOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialPurchaseOrderStatus.DRAFT, "非草稿不可编辑明细");

        var item = Optional.ofNullable(dto.getId())
            .flatMap(order::findItem)
            .orElseGet(order::createNewItem);

        MaterialCategory category = order.getCategory();
        Material material = materialRepository.require(dto.getMaterialId());
        AssertionUtils.must(material.getCategory() == category, "物料类型不匹配");

        item.setCategory(category);
        item.setMaterial(material);
        item.setQuantity(dto.getQuantity());
        item.setRemark(dto.getRemark());
        item.setSupplier(material.getSupplier());

        materialPurchaseOrderItemRepository.save(item);
        materialPurchaseOrderRepository.save(order);
        return materialPurchaseOrderConverter.toItemDto(item);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long orderId, Long itemId) {
        var order = materialPurchaseOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialPurchaseOrderStatus.DRAFT, "非草稿不可删除明细");
        var removed = order.removeItems(java.util.List.of(itemId));
        materialPurchaseOrderRepository.save(order);
        materialPurchaseOrderItemRepository.deleteAll(removed);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseOrderDto> getById(Long id) {
        return materialPurchaseOrderRepository.findById(id).map(materialPurchaseOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseOrderDto> getByNo(OrderNo no) {
        return materialPurchaseOrderRepository.findByNo(no).map(materialPurchaseOrderConverter::toDto);
    }
}
