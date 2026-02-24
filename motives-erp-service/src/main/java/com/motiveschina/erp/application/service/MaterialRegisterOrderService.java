package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialRegisterOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialRegisterOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrder;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderItem;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderRepository;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.material.MaterialTypeRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialRegisterOrderService {

    private final MaterialRegisterOrderRepository materialRegisterOrderRepository;
    private final MaterialRepository materialRepository;
    private final MaterialTypeRepository materialTypeRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;

    private final MaterialRegisterOrderConverter materialRegisterOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public MaterialRegisterOrderDto save(MaterialRegisterOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .flatMap(materialRegisterOrderRepository::findById)
            .orElseGet(MaterialRegisterOrder::new);

        AssertionUtils.must(order.getStatus() == MaterialRegisterOrderStatus.DRAFT, "只有草稿状态可修改");

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_REGISTER_ORDER));
            order.setStatus(MaterialRegisterOrderStatus.DRAFT);
        }

        var materialType = materialTypeRepository.findByCode(dto.getType());
        order.setType(materialType.getCode());
        order.setPath(materialType.getPath());
        order.setCategory(materialType.getCategory());
        order.setNature(materialType.getNature());
        order.setSupplier(dto.getSupplierId() != null ? supplierRepository.require(dto.getSupplierId()) : null);
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setSupplierArticle(dto.getSupplierArticle());
        order.setCustomerArticle(dto.getCustomerArticle());
        order.setSource(dto.getSource());
        order.setPurchaseUnit(dto.getPurchaseUnit());
        order.setPurchaseCurrency(dto.getPurchaseCurrency());
        order.setBaseUnit(dto.getBaseUnit());
        order.setInvoiceName(dto.getInvoiceName());
        order.setTechnique(dto.getTechnique());
        order.setConstruction(dto.getConstruction());
        order.setDensity(dto.getDensity());
        order.setComposition(dto.getComposition());
        order.setCompositionEn(dto.getCompositionEn());
        order.setInvoiceNameEn(dto.getInvoiceNameEn());
        order.setWeight(dto.getWeight());
        order.setConversionRate(dto.getConversionRate());
        order.setMinimumOrderQuantity(dto.getMinimumOrderQuantity());
        order.setProductionCycleDays(dto.getProductionCycleDays());
        order.setRemark(dto.getRemark());

        var items = CollectionUtils.emptyIfNull(dto.getItems());
        var dtoIds = items.stream()
            .map(MaterialRegisterOrderItemDto::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        order.getItems().removeIf(item -> !dtoIds.contains(item.getId()));
        for (MaterialRegisterOrderItemDto itemDto : items) {
            var item = Optional.ofNullable(itemDto.getId())
                .flatMap(order::findItem)
                .orElseGet(order::createItem);
            item.setSpecification(itemDto.getSpecification());
            item.setColor(itemDto.getColor());
            item.setColorEn(itemDto.getColorEn());
            item.setPrice(itemDto.getPrice());
            item.setSpecialPrice(itemDto.getSpecialPrice());
            item.setExclusivePrice(itemDto.getExclusivePrice());
            item.setInternalArticle(itemDto.getInternalArticle());
        }
        materialRegisterOrderRepository.save(order);
        return materialRegisterOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialRegisterOrderDto submit(Long id) {
        var order = materialRegisterOrderRepository.findById(id).orElseThrow();
        AssertionUtils.must(order.getStatus() == MaterialRegisterOrderStatus.DRAFT, "只有草稿状态可提交");
        AssertionUtils.must(order.getItems() != null && !order.getItems().isEmpty(), "至少需要一条明细");
        AssertionUtils.must(order.isEffective(), "表体须全部生效方可提交：每条明细需填写规格、颜色、单价");

        var materialType = materialTypeRepository.findByCode(order.getType());

        for (MaterialRegisterOrderItem item : order.getItems()) {
            var material = new Material();
            material.setSchemaVersion(Material.SCHEMA_V_2_0);
            material.setType(materialType.getCode());
            material.setPath(materialType.getPath());
            material.setCategory(materialType.getCategory());
            material.setNature(materialType.getNature());
            material.setSupplier(order.getSupplier());
            material.setCustomer(order.getCustomer());
            material.setSupplierArticle(order.getSupplierArticle());
            material.setCustomerArticle(order.getCustomerArticle());
            material.setSource(order.getSource());
            material.setPurchaseCurrency(order.getPurchaseCurrency());
            material.setInvoiceName(order.getInvoiceName());
            material.setInvoiceNameEn(order.getInvoiceNameEn());
            material.setTechnique(order.getTechnique());
            material.setConstruction(order.getConstruction());
            material.setDensity(order.getDensity());
            material.setComposition(order.getComposition());
            material.setCompositionEn(order.getCompositionEn());
            material.setWeight(order.getWeight());
            material.setConversionRate(order.getConversionRate());
            material.setMinimumOrderQuantity(order.getMinimumOrderQuantity());
            material.setProductionCycleDays(order.getProductionCycleDays());
            material.setRemark(order.getRemark());
            material.setSpecification(item.getSpecification());
            material.setColor(item.getColor());
            material.setColorEn(item.getColorEn());
            material.setPurchaseUnit(order.getPurchaseUnit());
            material.setBaseUnit(order.getBaseUnit());
            material.setInternalArticle(item.getInternalArticle());
            material.setPrice(item.getPrice());
            material.setSpecialPrice(item.getSpecialPrice());
            material.setExclusivePrice(item.getExclusivePrice());
            material.enable();
            materialRepository.save(material);
            item.setMaterialId(material.getId());
        }

        order.submit();
        return materialRegisterOrderConverter.toDto(materialRegisterOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = materialRegisterOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "只有草稿状态可删除");
        materialRegisterOrderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public Page<MaterialRegisterOrderDto> query(MaterialRegisterOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialRegisterOrder.class)
            .and(Objects.nonNull(query.getType()), (root, q, b) -> b.equal(root.get(MaterialRegisterOrder.Fields.type), query.getType()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(MaterialRegisterOrder.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialRegisterOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getSupplierArticle()), (root, q, b) -> b.like(root.get(MaterialRegisterOrder.Fields.supplierArticle), "%" + query.getSupplierArticle() + "%"))
            .and(StringUtils.isNotBlank(query.getInternalArticle()), (root, q, b) -> {
                if (q != null) {
                    q.distinct(true);
                }
                var itemRoot = root.join(MaterialRegisterOrder.Fields.items);
                return b.like(itemRoot.get(MaterialRegisterOrderItem.Fields.internalArticle), "%" + query.getInternalArticle() + "%");
            })
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialRegisterOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getCategory()), (root, q, b) -> b.equal(root.get(MaterialRegisterOrder.Fields.category), query.getCategory()))
            .getSpec();
        return materialRegisterOrderRepository.findAll(spec, pageable).map(materialRegisterOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialRegisterOrderDto> getById(Long id) {
        return materialRegisterOrderRepository.findById(id).map(materialRegisterOrderConverter::toDto);
    }
}
