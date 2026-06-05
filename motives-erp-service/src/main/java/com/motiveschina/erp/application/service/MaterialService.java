package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.price.MaterialPriceStatus;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.material.MaterialStatus;
import com.motiveschina.erp.domain.sys.material.MaterialTypeRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MaterialTypeRepository materialTypeRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final MaterialConverter materialConverter;
    private final MaterialBatchRepository materialBatchRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialDto save(MaterialDto dto) {
        var material = Optional.ofNullable(dto.getId())
            .map(materialRepository::require)
            .orElseGet(Material::new);

        var supplier = supplierRepository.require(dto.getSupplierId());
        var materialType = materialTypeRepository.require(dto.getTypeId());

        // 规则：换算率变更校验 - 禁止修改已有采购记录的物料换算率
        if (!material.isNew() && dto.getConversionRate() != null) {
            var oldConversionRate = material.getConversionRate();
            var newConversionRate = dto.getConversionRate();
            if (oldConversionRate != null && newConversionRate.compareTo(oldConversionRate) != 0) {
                var hasPurchaseRecords = materialBatchRepository.existsByMaterialId(material.getId());
                AssertionUtils.must(!hasPurchaseRecords, "该物料已有采购记录，禁止修改换算率");
            }
        }

        // 规则：单位一致性校验 - purchaseUnit与baseUnit不同时，conversionRate不能为1
        if (dto.getPurchaseUnit() != null && dto.getBaseUnit() != null
            && !dto.getPurchaseUnit().equals(dto.getBaseUnit())
            && dto.getConversionRate() != null
            && dto.getConversionRate().compareTo(BigDecimal.ONE) == 0) {
            AssertionUtils.must(false, "采购单位与基本单位不同时，换算率不能为1");
        }

        material.setType(materialType);
        material.setCategory(materialType.getCategory());
        material.setNature(materialType.getNature());
        material.setSupplier(supplier);
        material.setCustomer(Optional.ofNullable(dto.getCustomerId()).map(customerRepository::require).orElse(null));
        material.setSupplierArticle(dto.getSupplierArticle());
        material.setInternalArticle(dto.getInternalArticle());
        material.setCustomerArticle(dto.getCustomerArticle());
        material.setIsCustomerSpecified(dto.getIsCustomerSpecified());
        material.setPurchaseUnit(dto.getPurchaseUnit());
        material.setPurchaseCurrency(dto.getPurchaseCurrency());
        material.setBaseUnit(dto.getBaseUnit());
        material.setInvoiceName(dto.getInvoiceName());
        material.setTechnique(dto.getTechnique());
        material.setConstruction(dto.getConstruction());
        material.setDensity(dto.getDensity());
        material.setComposition(dto.getComposition());
        material.setCompositionEn(dto.getCompositionEn());
        material.setInvoiceNameEn(dto.getInvoiceNameEn());
        material.setSpecification(dto.getSpecification());
        material.setWeight(dto.getWeight());
        material.setConversionRate(null == dto.getConversionRate() ? BigDecimal.ZERO : dto.getConversionRate());
        material.setMinimumOrderQuantity(dto.getMinimumOrderQuantity());
        material.setProductionCycleDays(dto.getProductionCycleDays());
        material.setRemark(dto.getRemark());
        material.setColor(dto.getColor());
        material.setColorEn(dto.getColorEn());

        material.setStatus(dto.getStatus());

        if (material.isNew()) {
            material.setStatus(MaterialStatus.DRAFT);
        }

        materialRepository.save(material);
        return materialConverter.toDto(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDto submit(Long id) {
        var material = materialRepository.require(id);
        material.enable();
        materialRepository.save(material);
        return materialConverter.toDto(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDto enable(Long id) {
        var material = materialRepository.require(id);
        material.enable();
        materialRepository.save(material);
        return materialConverter.toDto(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDto disable(Long id) {
        var material = materialRepository.require(id);
        material.disable();
        materialRepository.save(material);
        return materialConverter.toDto(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var material = materialRepository.require(id);
        materialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialDto> getById(Long id) {
        return materialRepository.findById(id).map(materialConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialDto> query(MaterialQuery query, Pageable pageable) {
        var spec = Specifications.query(Material.class)
            .and(Objects.nonNull(query.getId()), (root, q, b) -> b.equal(root.get("id"), query.getId()))
            .and(Objects.nonNull(query.getTypeId()), (root, q, b) -> b.equal(root.get("type").get("id"), query.getTypeId()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getSupplierArticle()), (root, q, b) -> b.like(root.get("supplierArticle"), "%" + query.getSupplierArticle() + "%"))
            .and(StringUtils.isNotBlank(query.getCustomerArticle()), (root, q, b) -> b.like(root.get("customerArticle"), "%" + query.getCustomerArticle() + "%"))
            .and(StringUtils.isNotBlank(query.getInternalArticle()), (root, q, b) -> b.like(root.get("internalArticle"), "%" + query.getInternalArticle() + "%"))
            .and(StringUtils.isNotBlank(query.getKeyword()), (root, q, b) -> b.or(b.like(root.get("supplierArticle"), "%" + query.getKeyword() + "%"), b.like(root.get("internalArticle"), "%" + query.getKeyword() + "%")))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Boolean.TRUE.equals(query.getUnboundOnly()), (root, q, b) -> b.isNull(root.get("materialDevOrder")))
            .and(!Boolean.TRUE.equals(query.getUnboundOnly()) && Objects.nonNull(query.getMaterialDevOrderId()), (root, q, b) -> b.equal(root.get("materialDevOrder").get("id"), query.getMaterialDevOrderId()))
            .and(Boolean.TRUE.equals(query.getRequireEnabledPrice()), (root, q, b) -> {
                var subQuery = q.subquery(Long.class);
                var subRoot = subQuery.from(MaterialPrice.class);
                subQuery.select(b.literal(1L))
                    .where(
                        b.equal(subRoot.get("material").get("id"), root.get("id")),
                        b.equal(subRoot.get("status"), MaterialPriceStatus.ENABLED),
                        b.or(b.isFalse(subRoot.get("disabled")), b.isNull(subRoot.get("disabled")))
                    );
                return b.exists(subQuery);
            })
            .getSpec();
        return materialRepository.findAll(spec, pageable).map(materialConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialDto> search(String keyword, String category, Long supplierId, Long customerId, MaterialStatus status, Long materialDevOrderId, Boolean unboundOnly, Boolean requireEnabledPrice, Pageable pageable) {
        var spec = Specifications.query(Material.class)
            .and((root, q, b) -> b.or(
                b.like(root.get("supplierArticle"), "%" + keyword + "%"),
                b.like(root.get("internalArticle"), "%" + keyword + "%"),
                b.like(root.get("invoiceName"), "%" + keyword + "%"),
                b.like(root.get("code"), "%" + keyword + "%")
            ))
            .and(Objects.nonNull(category), (root, q, b) -> b.equal(root.get("materialType").get("code"), category))
            .and(Objects.nonNull(supplierId), (root, q, b) -> b.equal(root.get("supplier").get("id"), supplierId))
            .and(Objects.nonNull(customerId), (root, q, b) -> b.equal(root.get("customer").get("id"), customerId))
            .and(Objects.nonNull(status), (root, q, b) -> b.equal(root.get("status"), status))
            .and(Objects.isNull(status), (root, q, b) -> b.equal(root.get("status"), MaterialStatus.ENABLED))
            .and(Boolean.TRUE.equals(unboundOnly), (root, q, b) -> b.isNull(root.get("materialDevOrder")))
            .and(!Boolean.TRUE.equals(unboundOnly) && Objects.nonNull(materialDevOrderId), (root, q, b) -> b.equal(root.get("materialDevOrder").get("id"), materialDevOrderId))
            .and(Boolean.TRUE.equals(requireEnabledPrice), (root, q, b) -> {
                var subQuery = q.subquery(Long.class);
                var subRoot = subQuery.from(MaterialPrice.class);
                subQuery.select(b.literal(1L))
                    .where(
                        b.equal(subRoot.get("material").get("id"), root.get("id")),
                        b.equal(subRoot.get("status"), MaterialPriceStatus.ENABLED),
                        b.or(b.isFalse(subRoot.get("disabled")), b.isNull(subRoot.get("disabled")))
                    );
                return b.exists(subQuery);
            })
            .getSpec();
        return materialRepository.findAll(spec, pageable).map(materialConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialDto> listSimilar(Long supplierId, String supplierArticle, String customerArticle, String internalArticle) {
        var sa = supplierArticle != null && !supplierArticle.isBlank() ? supplierArticle.trim() : null;
        var ca = customerArticle != null && !customerArticle.isBlank() ? customerArticle.trim() : null;
        var ia = internalArticle != null && !internalArticle.isBlank() ? internalArticle.trim() : null;
        var spec = Specifications.query(Material.class)
            .and((root, q, b) -> b.equal(root.get("supplier").get("id"), supplierId))
            .and(StringUtils.isNotBlank(sa), (root, q, b) -> b.like(root.get("supplierArticle"), "%" + sa + "%"))
            .and(StringUtils.isNotBlank(ca), (root, q, b) -> b.like(root.get("customerArticle"), "%" + ca + "%"))
            .and(StringUtils.isNotBlank(ia), (root, q, b) -> b.like(root.get("internalArticle"), "%" + ia + "%"))
            .getSpec();
        return materialRepository.findAll(spec, PageRequest.of(0, Integer.MAX_VALUE)).getContent().stream()
            .map(materialConverter::toDto)
            .toList();
    }

    public String generateInternalArticle() {
        return ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_INTERNAL_ARTICLE).toString();
    }

}
