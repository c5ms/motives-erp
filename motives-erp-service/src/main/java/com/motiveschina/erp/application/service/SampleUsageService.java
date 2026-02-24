package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleUsageConverter;
import com.motiveschina.erp.application.model.dto.SampleUsageDto;
import com.motiveschina.erp.application.model.query.SampleUsageQuery;
import com.motiveschina.erp.application.model.vo.SampleUsageInventoryVo;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import com.motiveschina.erp.domain.develop.usage.SampleUsageRepository;
import com.motiveschina.erp.domain.develop.usage.SampleUsageStatus;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SampleUsageService {

    private final SampleUsageRepository sampleUsageRepository;
    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryManager inventoryManager;
    private final SampleUsageConverter sampleUsageConverter;
    private final ModelMapper modelMapper;

    @Transactional(rollbackFor = Exception.class)
    public SampleUsageDto save(SampleUsageDto dto) {
        var usage = Optional.ofNullable(dto.getId()).map(sampleUsageRepository::require).orElseGet(SampleUsage::new);
        if (usage.isNew()) {
            usage.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_RECEIPT));
            usage.setStatus(SampleUsageStatus.DRAFT);
        }
        usage.setCustomer(customerRepository.require(dto.getCustomerId()));
        usage.setStyle(dto.getStyleId() != null ? styleRepository.require(dto.getStyleId()) : null);
        usage.setStyleName(usage.getStyle() != null ? usage.getStyle().getStyleName() : null);
        usage.setPurpose(dto.getPurpose());
        usage.setDestination(dto.getDestination());
        usage.setIssueDate(dto.getIssueDate());
        usage.setRemark(dto.getRemark());
        usage.setQuantity(dto.getQuantity());
        return sampleUsageConverter.toDto(sampleUsageRepository.save(usage));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleUsageDto submit(Long id) {
        var usage = sampleUsageRepository.require(id);
        AssertionUtils.must(usage.getStatus() == SampleUsageStatus.DRAFT || usage.getStatus() == SampleUsageStatus.CANCELED, "只有草稿或已撤销状态可提交");
        AssertionUtils.must(usage.getQuantity() != null && usage.getQuantity() > 0, "请填写领用数量");
        usage.setStatus(SampleUsageStatus.EFFECTIVE);
        sampleUsageRepository.save(usage);
        inventoryManager.deductForSampleUsage(usage);
        return sampleUsageConverter.toDto(sampleUsageRepository.findWithItemsById(id).orElseThrow());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var usage = sampleUsageRepository.require(id);
        AssertionUtils.must(usage.getStatus() == SampleUsageStatus.DRAFT || usage.getStatus() == SampleUsageStatus.CANCELED, "只有草稿或已撤销状态可删除");
        sampleUsageRepository.delete(usage);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleUsageDto revoke(Long id) {
        var usage = sampleUsageRepository.require(id);
        AssertionUtils.must(usage.getStatus() == SampleUsageStatus.EFFECTIVE, "只有已生效状态可撤销");
        inventoryManager.cancelSampleUsage(usage);
        usage.setStatus(SampleUsageStatus.CANCELED);
        return sampleUsageConverter.toDto(sampleUsageRepository.save(usage));
    }

    @Transactional(readOnly = true)
    public Page<SampleUsageDto> query(SampleUsageQuery query, Pageable pageable) {
        var spec = Specifications.query(SampleUsage.class)
            .and(StringUtils.isNotBlank(query.getNo()), (r, q, b) -> b.like(r.get(SampleUsage.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get(SampleUsage.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (r, q, b) -> b.equal(r.get(SampleUsage.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(SampleUsage.Fields.status), query.getStatus()))
            .getSpec();
        return sampleUsageRepository.findAll(spec, pageable).map(sampleUsageConverter::toDto);
    }


    @Transactional(readOnly = true)
    public List<Inventory> listAvailableInventory(Long usageId) {
        var usage = sampleUsageRepository.require(usageId);
        AssertionUtils.must(usage.getStatus() == SampleUsageStatus.DRAFT || usage.getStatus() == SampleUsageStatus.CANCELED, "只有草稿或已撤销状态可查询可用库存");
        return inventoryRepository.findAvailableSampleGarment(usage.getCustomer().getId(), usage.getStyle().getCustomerStyleNo());
    }

    @Transactional(readOnly = true)
    public List<SampleUsageInventoryVo> listAvailableInventory(Long customerId, Long styleId) {
        var style = styleId != null ? styleRepository.require(styleId) : null;
        var styleNo = style != null ? style.getCustomerStyleNo() : null;
        return inventoryRepository.findAvailableSampleGarment(customerId, styleNo).stream()
            .map(inv -> {
                if (inv == null || inv.getQuantity() == null) return null;
                var vo = modelMapper.map(inv, SampleUsageInventoryVo.class);
                vo.setStyleNo(inv.getUnit() != null ? inv.getUnit().getStyleNo() : null);
                vo.setAvailableQty(inv.getQuantity().getAvailableQty());
                return vo;
            })
            .filter(Objects::nonNull)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<SampleUsageDto> getById(Long id) {
        return sampleUsageRepository.findWithItemsById(id).map(sampleUsageConverter::toDto);
    }
}
