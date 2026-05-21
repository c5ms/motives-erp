package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleBomConverter;
import com.motiveschina.erp.application.converter.SampleOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.SampleBomDto;
import com.motiveschina.erp.application.model.dto.SampleBomSkuConfigDto;
import com.motiveschina.erp.application.model.dto.SampleOrderChargeDto;
import com.motiveschina.erp.application.model.dto.SampleOrderDto;
import com.motiveschina.erp.application.model.dto.SampleOrderItemDto;
import com.motiveschina.erp.application.model.query.SampleOrderQuery;
import com.motiveschina.erp.application.manager.SampleManager;
import com.motiveschina.erp.domain.develop.bom.SampleBom;
import com.motiveschina.erp.domain.develop.bom.SampleBomAcquireType;
import com.motiveschina.erp.domain.develop.bom.SampleBomRepository;
import com.motiveschina.erp.domain.develop.bom.SampleBomSkuConfig;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequest;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestRepository;
import com.motiveschina.erp.domain.develop.material.SampleMaterialPurchaseStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialReceiveStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestType;
import com.motiveschina.erp.domain.develop.order.*;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SampleOrderService {

    private final com.motiveschina.erp.domain.develop.order.SampleOrderRepository sampleOrderRepository;
    private final SampleOrderItemRepository sampleOrderItemRepository;
    private final SampleProductionScheduleRepository sampleProductionScheduleRepository;
    private final SampleBomRepository sampleBomRepository;
    private final SampleMaterialRequestRepository sampleMaterialRequestRepository;
    private final MaterialRepository materialRepository;
    private final SampleManager sampleManager;
    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final SampleOrderConverter sampleOrderConverter;
    private final SampleBomConverter sampleBomConverter;

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto save(SampleOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(sampleOrderRepository::require)
            .orElseGet(SampleOrder::new);

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_ORDER));
            order.setStatus(SampleOrderStatus.DRAFT);
        }

        order.setCustomer(customerRepository.require(dto.getCustomerId()));
        order.setStyle(styleRepository.require(dto.getStyleId()));
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setRemark(dto.getRemark());
        order.setRoundNo(dto.getRoundNo());
        order.setRequirement(dto.getRequirement());
        order.setChargeCurrency(dto.getChargeCurrency());

        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SampleOrderItemDto> saveItems(Long orderId, List<SampleOrderItemDto> itemDtos) {
        var order = sampleOrderRepository.require(orderId);
        var saved = new ArrayList<SampleOrderItem>();
        for (var itemDto : itemDtos) {
            var item = Optional.ofNullable(itemDto.getId()).flatMap(order::findItem).orElseGet(order::createItem);
            item.setColor(itemDto.getColor());
            item.setSize(itemDto.getSize());
            item.setQuantity(itemDto.getQuantity());
            item.setDescription(itemDto.getDescription());
            saved.add(item);
            sampleOrderItemRepository.save(item);
        }
        order.tidy();
        sampleOrderRepository.save(order);

        recalculateAllBomDemandQty(order);

        return saved.stream().map(sampleOrderConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var order = sampleOrderRepository.require(orderId);
        order.removeItems(itemIds);
        order.tidy();
        sampleOrderRepository.save(order);

        recalculateAllBomDemandQty(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SampleOrderChargeDto> saveCharges(Long orderId, List<SampleOrderChargeDto> chargeDtos) {
        var order = sampleOrderRepository.require(orderId);
        var saved = new ArrayList<SampleOrderCharge>();
        for (var chargeDto : chargeDtos) {
            var charge = Optional.ofNullable(chargeDto.getId()).flatMap(order::findCharge).orElseGet(order::createCharge);
            charge.setFeeType(chargeDto.getFeeType());
            charge.setAmount(chargeDto.getAmount());
            charge.setRemark(chargeDto.getRemark());
            saved.add(charge);
        }
        order.tidy();
        sampleOrderRepository.save(order);
        return saved.stream().map(sampleOrderConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCharges(Long orderId, List<Long> chargeIds) {
        var order = sampleOrderRepository.require(orderId);
        order.removeCharges(chargeIds);
        order.tidy();
        sampleOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = sampleOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.DRAFT, "只有草稿状态可删除");
        sampleProductionScheduleRepository.findBySampleOrderId(id).ifPresent(sampleProductionScheduleRepository::delete);
        sampleOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto submit(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndChargesAndBoms(id).orElseThrow();
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.DRAFT, "只有草稿状态可提交");
        order.submitNew();
        sampleManager.planFor(order);

        autoCreateSampleMaterialRequests(order);

        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto schedule(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(id).orElseThrow();
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.SUBMITTED, "只有已提交状态可排产");
        order.schedule();
        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto startProduction(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(id).orElseThrow();
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.SCHEDULED,
            "只有已排产状态可开始生产");

        // 移除齐备校验：允许在未齐备时开始生产（用户自行判断）
        // AssertionUtils.must(order.isAllBomReady(), "所有BOM物料必须齐备才能开始生产");

        order.startProduction();
        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto qualityCheck(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(id).orElseThrow();
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.IN_PRODUCTION, "只有生产中状态可质检");
        order.qualityCheck();
        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto complete(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(id).orElseThrow();
        AssertionUtils.must(order.getStatus() != SampleOrderStatus.DRAFT, "草稿状态不能完成");
        AssertionUtils.must(order.getStatus() != SampleOrderStatus.COMPLETED, "打样单已完成");
        AssertionUtils.must(order.getStatus() != SampleOrderStatus.CANCELED, "已取消的打样单不能完成");
        order.complete();
        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(readOnly = true)
    public Optional<SampleOrderDto> getById(Long id) {
        return sampleOrderRepository.findByIdWithItemsAndCharges(id).map(sampleOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SampleOrderDto> query(SampleOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(SampleOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (r, q, b) -> b.like(r.get(SampleOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getRoundNo()), (r, q, b) -> b.like(r.get(SampleOrder.Fields.roundNo), "%" + query.getRoundNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get(SampleOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (r, q, b) -> b.equal(r.get(SampleOrder.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(SampleOrder.Fields.status), query.getStatus()))
            .getSpec();
        return sampleOrderRepository.findAll(spec, pageable).map(sampleOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SampleOrderDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(SampleOrder.class)
            .and((r, q, b) -> b.like(r.get(SampleOrder.Fields.no).as(String.class), "%" + keyword + "%"));
        return sampleOrderRepository.findAll(spec.getSpec(), pageable).map(sampleOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleBomDto saveBom(Long orderId, SampleBomDto dto) {
        var order = sampleOrderRepository.require(orderId);

        AssertionUtils.must(!order.getItems().isEmpty(), "无打样条目，无法保存BOM");

        if (!Boolean.TRUE.equals(dto.getIsSkuBased())) {
            AssertionUtils.must(dto.getMaterialId() != null, "统一物料模式下物料字典必填");
        } else {
            AssertionUtils.must(dto.getSkuConfigs() != null && dto.getSkuConfigs().stream().anyMatch(c -> c.getMaterialId() != null), "分用料模式下至少需要选择一个SKU物料");
        }

        var bom = Optional.ofNullable(dto.getId())
            .flatMap(order::findBom)
            .orElseGet(order::createBom);

        if (!Boolean.TRUE.equals(dto.getIsSkuBased())) {
            var material = materialRepository.require(dto.getMaterialId());
            bom.setMaterial(material);
            bom.setCategory(material.getCategory());
        } else {
            bom.setMaterial(null);
            bom.setCategory(null);
        }

        bom.setPurchaseConsumption(dto.getPurchaseConsumption());
        bom.setAcquireType(dto.getAcquireType() != null ? dto.getAcquireType() : SampleBomAcquireType.SELF_PURCHASE);
        bom.setIsSkuBased(dto.getIsSkuBased() != null ? dto.getIsSkuBased() : false);
        bom.setRemark(dto.getRemark());

        if (dto.getSkuConfigs() != null && !dto.getSkuConfigs().isEmpty()) {
            bom.setSkuConfigs(toSkuConfigEntities(dto.getSkuConfigs()));
        }

        if (bom.getPurchaseConsumption() != null && !order.getItems().isEmpty()) {
            bom.calculateDemandQty(order.getItems());
        }

        sampleBomRepository.save(bom);

        return sampleBomConverter.toDto(bom);
    }

    private List<SampleBomSkuConfig> toSkuConfigEntities(List<SampleBomSkuConfigDto> dtoList) {
        return dtoList.stream()
            .map(dto -> {
                var config = new SampleBomSkuConfig();
                config.setSampleOrderItemId(dto.getSampleOrderItemId());
                config.setMaterialId(dto.getMaterialId());
                config.setDemandQty(dto.getDemandQty());
                return config;
            })
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SampleBomDto> saveBoms(Long orderId, List<SampleBomDto> bomDtos) {
        var saved = new ArrayList<SampleBomDto>();
        for (var dto : bomDtos) {
            saved.add(saveBom(orderId, dto));
        }
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBoms(Long orderId, List<Long> bomIds) {
        var order = sampleOrderRepository.require(orderId);
        order.removeBoms(bomIds);
        sampleOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleBomDto markBomReady(Long orderId, Long bomId) {
        var order = sampleOrderRepository.require(orderId);

        // 规则1：打样单未开始生产时允许手动齐备
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.DRAFT
            || order.getStatus() == SampleOrderStatus.SUBMITTED
            || order.getStatus() == SampleOrderStatus.SCHEDULED,
            "打样单已开始生产，无法手动齐备");

        var bom = order.findBom(bomId).orElseThrow();

        // 规则2：检查是否有未完成的样料申请单
        var requests = sampleMaterialRequestRepository.findBySampleBomId(bomId);
        var hasUnfinishedRequests = requests.stream()
            .anyMatch(r -> !r.isCompleted());

        AssertionUtils.must(!hasUnfinishedRequests || requests.isEmpty(),
            "存在未完成的样料申请单，请先标记完成");

        bom.markReady();
        sampleBomRepository.save(bom);
        return sampleBomConverter.toDto(bom);
    }

    /**
     * 取消BOM齐备标记
     * 规则：打样单未开始生产时允许取消
     * 场景：重新计算齐备状态（基于样料申请单）
     */
    @Transactional(rollbackFor = Exception.class)
    public SampleBomDto cancelBomReady(Long orderId, Long bomId) {
        var order = sampleOrderRepository.require(orderId);

        // 规则1：打样单未开始生产时允许取消齐备
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.DRAFT
            || order.getStatus() == SampleOrderStatus.SUBMITTED
            || order.getStatus() == SampleOrderStatus.SCHEDULED,
            "打样单已开始生产，无法取消齐备");

        var bom = order.findBom(bomId).orElseThrow();

        // 规则2：重新计算齐备状态（基于样料申请单）
        var requests = sampleMaterialRequestRepository.findBySampleBomId(bomId);
        bom.setIsReady(bom.calculateIsReady(requests));
        sampleBomRepository.save(bom);

        return sampleBomConverter.toDto(bom);
    }

    @Transactional(readOnly = true)
    public List<SampleBomDto> getBoms(Long orderId) {
        return sampleBomRepository.findBySampleOrderId(orderId)
            .stream()
            .map(sampleBomConverter::toDto)
            .toList();
    }

    /**
     * 重算所有BOM的需求量
     * 规则：打样条目变更后，自动重算所有BOM的需求量
     */
    private void recalculateAllBomDemandQty(com.motiveschina.erp.domain.develop.order.SampleOrder order) {
        var boms = sampleBomRepository.findBySampleOrderId(order.getId());
        for (var bom : boms) {
            if (bom.getPurchaseConsumption() != null && !order.getItems().isEmpty()) {
                bom.calculateDemandQty(order.getItems());
                sampleBomRepository.save(bom);
            }
        }
    }

    /**
     * 自动创建样料采购单
     * 规则：我司采购类型+有需求量，在打样单提交时自动创建
     */
    private void autoCreateSampleMaterialRequests(com.motiveschina.erp.domain.develop.order.SampleOrder order) {
        var boms = sampleBomRepository.findBySampleOrderId(order.getId());
        for (var bom : boms) {
            // 规则：仅处理我司采购类型
            if (bom.getAcquireType() != SampleBomAcquireType.SELF_PURCHASE) continue;

            if (!Boolean.TRUE.equals(bom.getIsSkuBased())) {
                // 场景：统一物料模式，创建一个样料采购单
                if (bom.getTotalDemandQty().compareTo(BigDecimal.ZERO) > 0 && bom.getMaterial() != null) {
                    var request = new SampleMaterialRequest();
                    request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_MATERIAL_REQUEST));
                    request.setSampleOrderId(order.getId());
                    request.setSampleBomId(bom.getId());
                    request.setRequestType(SampleMaterialRequestType.SAMPLE_BUY);
                    request.setPurchaseStatus(SampleMaterialPurchaseStatus.PENDING_PURCHASE);
                    request.setReceiveStatus(SampleMaterialReceiveStatus.PENDING_RECEIVE);

                    request.setMaterial(bom.getMaterial());
                    request.setMaterialName(bom.getMaterial().getInvoiceName());
                    request.setMaterialCode(bom.getMaterial().getCode());
                    request.setCategory(bom.getMaterial().getCategory());
                    request.setUnit(bom.getMaterial().getBaseUnit());

                    request.setDemandQty(bom.getTotalDemandQty());
                    request.setPurchaseQty(bom.getTotalDemandQty());

                    sampleMaterialRequestRepository.save(request);
                }
            } else {
                // 场景：分用料模式，为每个SKU配置创建样料采购单
                if (bom.getSkuConfigs() == null || bom.getSkuConfigs().isEmpty()) continue;

                for (var config : bom.getSkuConfigs()) {
                    // 规则：仅处理有物料且有需求量的配置
                    if (config.getMaterialId() != null
                        && config.getDemandQty() != null
                        && config.getDemandQty().compareTo(BigDecimal.ZERO) > 0) {

                        var material = materialRepository.require(config.getMaterialId());
                        var request = new SampleMaterialRequest();
                        request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_MATERIAL_REQUEST));
                        request.setSampleOrderId(order.getId());
                        request.setSampleBomId(bom.getId());
                        request.setRequestType(SampleMaterialRequestType.SAMPLE_BUY);
                        request.setPurchaseStatus(SampleMaterialPurchaseStatus.PENDING_PURCHASE);
                        request.setReceiveStatus(SampleMaterialReceiveStatus.PENDING_RECEIVE);

                        request.setMaterial(material);
                        request.setMaterialName(material.getInvoiceName());
                        request.setMaterialCode(material.getCode());
                        request.setCategory(material.getCategory());
                        request.setUnit(material.getBaseUnit());

                        request.setDemandQty(config.getDemandQty());
                        request.setPurchaseQty(config.getDemandQty());

                        sampleMaterialRequestRepository.save(request);
                    }
                }
            }
        }
    }
}
