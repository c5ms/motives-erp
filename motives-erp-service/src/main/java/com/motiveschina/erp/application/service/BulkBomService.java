package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkBomConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkBomGroupDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.query.BulkBomQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.material.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;

    private final MaterialManager materialManager;

    private final BulkBomConverter bulkBomConverter;
    private final BulkOrderConverter bulkOrderConverter;
    private final MaterialRequestConverter materialRequestConverter;

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto save(BulkBomDto dto) {
        var plan = Optional.ofNullable(dto.getId())
            .map(bulkBomRepository::require)
            .orElseGet(BulkBom::new);

        var customer = customerRepository.require(dto.getCustomerId());
        plan.setCustomer(customer);
        plan.setStyle(styleRepository.require(dto.getStyleId()));
        plan.setRemark(dto.getRemark());

        if (plan.isNew()) {
            plan.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_BOM));
            plan.setStatus(BulkBomStatus.DRAFT);
            plan.createBom(true);
        }

        plan.tidy();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var plan = bulkBomRepository.require(id);
        AssertionUtils.must(plan.getStatus() == BulkBomStatus.DRAFT, "非草稿状态不允许删除");
        bulkBomRepository.delete(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto submit(Long id) {
        var plan = bulkBomRepository.require(id);
        plan.submit();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto close(Long id) {
        var plan = bulkBomRepository.require(id);
        plan.close();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto reopen(Long id) {
        var plan = bulkBomRepository.require(id);
        plan.reopen();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(plan);
    }

    @Transactional(readOnly = true)
    public Optional<BulkBomDto> getById(Long id) {
        return bulkBomRepository.findById(id).map(bulkBomConverter::toDto);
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
        var bom = bulkBomRepository.require(planId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        bom.boundOrders(addedOrders);
        bom.tidy();
        bulkBomRepository.save(bom);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomDto removeOrders(Long planId, List<Long> orderIds) {
        var orders = bulkOrderRepository.findAllById(orderIds);
        var plan = bulkBomRepository.require(planId);

        for (BulkOrder order : orders) {
            boolean hasAnyMaterialSchedule = materialPurchaseScheduleRepository.existsByBulkOrderId(order.getId());
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该订单已有物料正在采购，不可移除！");
            materialManager.removeFor(order);
            plan.unboundOrder(order.getId());
        }

        plan.tidy();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(plan);
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listAvailableOrders(Long bomId) {
        var bom = bulkBomRepository.require(bomId);
        return bulkOrderRepository.findAvailableOrdersForBom(bom.getCustomer().getId(), bom.getStyle().getId(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .map(bulkOrderConverter::toDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listBoundOrders(Long bomId) {
        var plan = bulkBomRepository.require(bomId);
        return plan.getOrders().stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialRequestDto> listMaterialRequest(Long planId) {
        var plan = bulkBomRepository.require(planId);
        var materials = plan.getGroups().stream()
            .flatMap(bom -> bom.getMaterials().stream())
            .map(BulkMaterial::getId)
            .toList();
        if (materials.isEmpty()) {
            return List.of();
        }
        return materialRequestRepository.findAll().stream()
            .filter(p -> materials.contains(p.getBulkMaterialId()))
            .map(materialRequestConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomGroupDto createBom(Long planId) {
        var plan = bulkBomRepository.require(planId);
        var bom = plan.createBom();
        plan.tidy();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomGroupDto saveBom(BulkBomGroupDto dto) {
        var plan = bulkBomRepository.require(dto.getBomId());
        var bom = plan.getGroups().stream()
            .filter(b -> b.hasTheSameId(dto.getId()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("BOM不存在"));

        bom.setConfigByOrder(dto.getConfigByOrder() != null && dto.getConfigByOrder());
        bom.setConfigByColor(dto.getConfigByColor() != null && dto.getConfigByColor());
        bom.setConfigBySize(dto.getConfigBySize() != null && dto.getConfigBySize());
        bom.setConsumptionSeparated(dto.getIsConsumptionSeparated() != null && dto.getIsConsumptionSeparated());

        plan.tidy();
        bulkBomRepository.save(plan);
        return bulkBomConverter.toDto(bom);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBom(Long bomId) {
        var bom = bulkBomGroupRepository.require(bomId);
        AssertionUtils.mustNot(bom.isDefault(), "默认BOM不允许删除");

        bulkBomGroupRepository.delete(bom);
        bulkBomGroupRepository.flush();

        var plan = bom.getBom();
        plan.tidy();
        bulkBomRepository.save(plan);
    }

}
