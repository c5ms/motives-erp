package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPriceConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.MaterialPriceManager;
import com.motiveschina.erp.application.manager.ReviewManager;
import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.query.MaterialPriceQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.price.MaterialPriceRepository;
import com.motiveschina.erp.domain.material.price.MaterialPriceStatus;
import com.motiveschina.erp.domain.material.price.MaterialPriceType;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.material.MaterialStatus;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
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
public class MaterialPriceService {

    private final MaterialPriceRepository materialPriceRepository;
    private final MaterialRepository materialRepository;
    private final CustomerRepository customerRepository;
    private final MaterialPriceConverter materialPriceConverter;
    private final ReviewManager reviewManager;
    private final MaterialPriceManager materialPriceManager;

    @Transactional(readOnly = true)
    public Optional<MaterialPriceDto> getById(Long id) {
        return materialPriceRepository.findById(id).map(materialPriceConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialPriceDto> query(MaterialPriceQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPrice.class)
            .and(Objects.nonNull(query.getMaterialId()), (root, q, b) -> b.equal(root.get(MaterialPrice.Fields.material).get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getPriceType()), (root, q, b) -> b.equal(root.get(MaterialPrice.Fields.priceType), query.getPriceType()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialPrice.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPrice.Fields.status), query.getStatus()))
            .getSpec();
        var page = materialPriceRepository.findAll(spec, pageable);
        return page.map(materialPriceConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialPriceDto> listEnabledByMaterial(Long materialId, String currency) {
        List<MaterialPrice> prices;
        
        if (currency != null && !currency.isBlank()) {
            prices = materialPriceRepository.findByMaterial_IdAndStatusAndCurrency(materialId, MaterialPriceStatus.ENABLED, currency);
        } else {
            prices = materialPriceRepository.findByMaterial_IdAndStatus(materialId, MaterialPriceStatus.ENABLED);
        }
        
        return prices.stream()
            .map(materialPriceConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto save(MaterialPriceDto dto) {
        AssertionUtils.must(dto.getMaterialId() != null, "物料不能为空");
        AssertionUtils.must(dto.getPriceType() != null, "价格类型不能为空");
        AssertionUtils.must(dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) > 0, "价格必须大于0");
        AssertionUtils.must(dto.getCurrency() != null && !dto.getCurrency().isBlank(), "币种不能为空");

        var material = materialRepository.require(dto.getMaterialId());
        AssertionUtils.must(material.getStatus() == MaterialStatus.ENABLED, "物料必须为已启用状态");

        if (dto.getPriceType() == MaterialPriceType.EXCLUSIVE) {
            AssertionUtils.must(dto.getCustomerId() != null, "独占价必须关联客户");
        }

        validatePriceUniqueness(dto.getMaterialId(), dto.getPriceType(), dto.getCustomerId(), dto.getPrice(), dto.getId());

        var materialPrice = Optional.ofNullable(dto.getId())
            .flatMap(materialPriceRepository::findById)
            .orElseGet(MaterialPrice::new);

        if (materialPrice.getId() == null) {
            materialPrice.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PRICE));
            materialPrice.setStatus(MaterialPriceStatus.DRAFT);
        }

        materialPrice.setMaterial(material);
        materialPrice.setPriceType(dto.getPriceType());
        materialPrice.setPrice(dto.getPrice());
        materialPrice.setCurrency(dto.getCurrency());
        materialPrice.setRemark(dto.getRemark());

        if (dto.getCustomerId() != null) {
            var customer = customerRepository.require(dto.getCustomerId());
            materialPrice.setCustomer(customer);
        } else {
            materialPrice.setCustomer(null);
        }

        materialPriceRepository.save(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto approve(Long id) {
        var materialPrice = materialPriceRepository.require(id);
        materialPriceManager.agree(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto reject(Long id) {
        var materialPrice = materialPriceRepository.require(id);
        materialPrice.reject();
        materialPriceRepository.save(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto resubmit(Long id) {
        var materialPrice = materialPriceRepository.require(id);

        validatePriceUniqueness(
            materialPrice.getMaterial().getId(),
            materialPrice.getPriceType(),
            materialPrice.getCustomer() != null ? materialPrice.getCustomer().getId() : null,
            materialPrice.getPrice(),
            id);

        materialPrice.resubmit();
        reviewManager.startReview(materialPrice);
        materialPriceRepository.save(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto submit(Long id) {
        var materialPrice = materialPriceRepository.require(id);

        validatePriceUniqueness(
            materialPrice.getMaterial().getId(),
            materialPrice.getPriceType(),
            materialPrice.getCustomer() != null ? materialPrice.getCustomer().getId() : null,
            materialPrice.getPrice(),
            id);

        reviewManager.startReview(materialPrice);
        materialPriceRepository.save(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto enable(Long id) {
        var materialPrice = materialPriceRepository.require(id);
        materialPrice.enable();
        materialPriceRepository.save(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPriceDto disable(Long id) {
        var materialPrice = materialPriceRepository.require(id);
        materialPrice.disable();
        materialPriceRepository.save(materialPrice);
        return materialPriceConverter.toDto(materialPrice);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var materialPrice = materialPriceRepository.require(id);
        AssertionUtils.must(materialPrice.getStatus() == MaterialPriceStatus.DRAFT, "只有草稿状态可删除");
        materialPriceRepository.delete(materialPrice);
    }

    private void validatePriceUniqueness(Long materialId, MaterialPriceType priceType, Long customerId, BigDecimal price, Long excludeId) {
        var allPrices = materialPriceRepository.findByMaterial_IdAndPriceTypeAndCustomer_Id(materialId, priceType, customerId);
        for (MaterialPrice existing : allPrices) {
            if (!Objects.equals(existing.getId(), excludeId) && existing.getPrice().compareTo(price) == 0) {
                AssertionUtils.must(false, "该物料已存在相同价格数值：" + price);
            }
        }
    }
}
