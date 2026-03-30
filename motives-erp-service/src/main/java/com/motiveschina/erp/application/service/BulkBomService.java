package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkBomConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkBomGroupDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.query.BulkBomQuery;
import com.motiveschina.erp.application.service.manager.MaterialDemandCalculator;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.bulk.bom.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import cn.hutool.core.bean.BeanUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkBomService {

    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkBomRepository bulkBomRepository;
    private final BulkBomGroupRepository bulkBomGroupRepository;
    private final SysFileRepository sysFileRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    private final MaterialManager materialManager;
    private final ProductionManager productionManager;
    private final MaterialDemandCalculator materialDemandCalculator;

    private final BulkBomConverter bulkBomConverter;
    private final BulkOrderConverter bulkOrderConverter;
    private final MaterialRequestConverter materialRequestConverter;

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto save(BulkBomDto dto) {
        BulkBom bom = Optional.ofNullable(dto.getId())
            .map(bulkBomRepository::require)
            .orElseGet(BulkBom::new);

        if (bom.isNew()) {
            bom.setCustomer(customerRepository.require(dto.getCustomerId()));
            bom.setStyle(styleRepository.require(dto.getStyleId()));

            bom.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_BOM));
            bom.setStatus(BulkBomStatus.DRAFT);
            bom.createGroup(true);
        }

        bom.setRemark(dto.getRemark());

        var orders = bom.getId() != null ? bulkOrderRepository.findByBulkBomId(bom.getId()) : List.<BulkOrder>of();
        bom.update(orders);
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BulkBom bom = bulkBomRepository.require(id);
        AssertionUtils.must(bom.getStatus() == BulkBomStatus.DRAFT, "非草稿状态不允许删除");
        bulkBomRepository.delete(bom);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto submit(Long id) {
        BulkBom bom = bulkBomRepository.require(id);
        bom.submit();
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(readOnly = true)
    public Optional<BulkBomDto> getById(Long id) {
        return bulkBomRepository.findByIdWithImages(id).map(bulkBomConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<SysFileVo> listImages(Long bomId) {
        BulkBom bom = bulkBomRepository.findByIdWithImages(bomId).orElse(null);
        if (bom == null || bom.getImages() == null) return List.of();
        return bom.getImages().stream()
            .map(f -> BeanUtil.copyProperties(f, SysFileVo.class))
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public SysFileVo addImage(Long bomId, Long sysFileId) {
        BulkBom bom = bulkBomRepository.findByIdWithImages(bomId).orElseGet(() -> bulkBomRepository.require(bomId));
        AssertionUtils.must(bom.getStatus() == BulkBomStatus.DRAFT, "只有草稿状态的 BOM 可编辑图片");
        if (bom.getImages() == null) bom.setImages(new java.util.ArrayList<>());
        var sysFile = sysFileRepository.require(sysFileId);
        bom.getImages().add(sysFile);
        bulkBomRepository.save(bom);
        return BeanUtil.copyProperties(sysFile, SysFileVo.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeImage(Long bomId, Long sysFileId) {
        BulkBom bom = bulkBomRepository.findByIdWithImages(bomId).orElseThrow();
        AssertionUtils.must(bom.getStatus() == BulkBomStatus.DRAFT, "只有草稿状态的 BOM 可删除图片");
        bom.getImages().removeIf(sf -> Objects.equals(sf.getId(), sysFileId));
        bulkBomRepository.save(bom);
    }

    @Transactional(readOnly = true)
    public Page<BulkBomDto> query(BulkBomQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkBom.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(BulkBom.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(BulkBom.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(BulkBom.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(BulkBom.Fields.status), query.getStatus()))
            .getSpec();
        return bulkBomRepository.findAll(spec, pageable).map(bulkBomConverter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto addOrders(Long planId, List<Long> orderIds) {
        BulkBom bom = bulkBomRepository.require(planId);
        List<BulkOrder> addedOrders = bulkOrderRepository.findAllById(orderIds);
        for (var order : addedOrders) {
            order.setBom(bom);
        }
        bulkOrderRepository.saveAll(addedOrders);

        var orders = bulkOrderRepository.findByBulkBomId(bom.getId());
        bom.update(orders);
        bom.markMrpDirty();
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto removeOrders(Long planId, List<Long> orderIds) {
        List<BulkOrder> orders = bulkOrderRepository.findAllById(orderIds);
        BulkBom bom = bulkBomRepository.require(planId);

        for (BulkOrder order : orders) {
            boolean hasAnyMaterialSchedule = materialPurchaseScheduleRepository.existsByBulkOrder_Id(order.getId());
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该订单已有物料正在采购，不可移除！");
            order.setBom(null);
        }

        bulkOrderRepository.saveAll(orders);

        var boundOrders = bulkOrderRepository.findByBulkBomId(bom.getId());
        bom.update(boundOrders);
        bom.markMrpDirty();
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listAvailableOrders(Long bomId) {
        BulkBom bom = bulkBomRepository.require(bomId);
        return bulkOrderRepository.findAvailableOrdersForBom(bom.getCustomer().getId(), bom.getStyle().getId(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listBoundOrders(Long bomId) {
        return bulkOrderRepository.findByBulkBomId(bomId).stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialRequestDto> listMaterialRequest(Long planId) {
        return materialRequestRepository.findByBulkBom_Id(planId)
            .stream()
            .map(materialRequestConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialRequestDto> calculateMaterialRequest(Long planId) {
        var bom = bulkBomRepository.require(planId);

        var orders = bulkOrderRepository.findByBulkBomId(bom.getId());
        bom.update(orders);
        bulkBomRepository.save(bom);

        var boundOrderIds = orders.stream().map(BulkOrder::getId).collect(Collectors.toSet());
        var requests = materialRequestRepository.findByBulkBom_Id(bom.getId());
        var orphanOrderIds = requests.stream()
            .map(r -> r.getBulkOrder() != null ? r.getBulkOrder().getId() : null)
            .filter(Objects::nonNull)
            .filter(id -> !boundOrderIds.contains(id))
            .distinct()
            .toList();
        for (var orderId : orphanOrderIds) {
            materialDemandCalculator.removePurchaseDemand(bulkOrderRepository.require(orderId));
        }

        var effectiveOrders = orders.stream().filter(BulkOrder::isEffective).toList();
        var invalidOrders = orders.stream().filter(o -> !o.isEffective()).toList();

        for (var order : invalidOrders) {
            materialDemandCalculator.removePurchaseDemand(order);
        }

        var materials = bom.getGroups().stream()
            .flatMap(g -> g.getMaterials().stream())
            .toList();

        for (var material : materials) {
            for (var order : effectiveOrders) {
                materialDemandCalculator.calculatePurchaseDemand(material, order);
            }
        }

        for (var order : effectiveOrders) {
            var schedules = productionScheduleRepository.findByBulkOrderId(order.getId());
            for (var schedule : schedules) {
                materialDemandCalculator.calculateProductionDemand(schedule, materials);
            }
        }

        bom.markMrpCalculated();
        bulkBomRepository.save(bom);
        return listMaterialRequest(planId);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomGroupDto createBomGroup(Long planId) {
        BulkBom bom = bulkBomRepository.require(planId);
        BulkBomGroup group = bom.createGroup();
        var orders = bulkOrderRepository.findByBulkBomId(bom.getId());
        bom.update(orders);
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(group);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomGroupDto saveBom(BulkBomGroupDto dto) {
        BulkBom bom = bulkBomRepository.require(dto.getBomId());
        Optional<BulkBomGroup> groupOptional = bom.getGroups().stream()
            .filter(b -> b.hasTheSameId(dto.getId()))
            .findFirst();

        if (groupOptional.isEmpty()) {
            throw BusinessException.of("BOM 不存在");
        }

        BulkBomGroup group = groupOptional.get();
        group.setConfigByOrder(dto.getConfigByOrder() != null && dto.getConfigByOrder());
        group.setConfigByColor(dto.getConfigByColor() != null && dto.getConfigByColor());
        group.setConfigBySize(dto.getConfigBySize() != null && dto.getConfigBySize());

        var orders = bulkOrderRepository.findByBulkBomId(bom.getId());
        bom.update(orders);
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(group);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBom(Long bomId) {
        BulkBomGroup bomGroup = bulkBomGroupRepository.require(bomId);
        AssertionUtils.mustNot(bomGroup.isDefault(), "默认 BOM 不允许删除");

        bulkBomGroupRepository.delete(bomGroup);
        bulkBomGroupRepository.flush();

        BulkBom bom = bomGroup.getBom();
        var orders = bulkOrderRepository.findByBulkBomId(bom.getId());
        bom.update(orders);
        bulkBomRepository.save(bom);
    }

}
