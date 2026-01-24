package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.bulk.bom.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.application.model.dto.BulkBomGroupDto;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.query.BulkBomQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlan;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanRepository;
import com.motiveschina.erp.domain.purchase.plan.MaterialScheduleRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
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
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkBomRepository bulkBomRepository;
    private final BulkBomGroupRepository bulkBomGroupRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    private final MaterialPlanManager materialPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public BulkBom save(BulkBomDto dto) {
        var plan = Optional.ofNullable(dto.getId())
            .map(bulkBomRepository::require)
            .orElseGet(BulkBom::new);

        var customer = customerRepository.require(dto.getCustomerId());
        plan.setCustomer(customer);
        plan.setName(dto.getName());
        plan.setRemark(dto.getRemark());

        if (plan.isNew()) {
            plan.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER_PLAN));
            plan.setStyleNo(dto.getStyleNo());
            plan.setStatus(BulkBomStatus.DRAFT);
            plan.createBom(true);
        }

        plan.tidy();
        return bulkBomRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var plan = bulkBomRepository.require(id);
        AssertionUtils.must(plan.getStatus() == BulkBomStatus.DRAFT, "非草稿状态不允许删除");
        bulkBomRepository.delete(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBom submit(Long id) {
        var plan = bulkBomRepository.require(id);
        plan.submit();
        return bulkBomRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBom close(Long id) {
        var plan = bulkBomRepository.require(id);
        plan.close();
        return bulkBomRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBom reopen(Long id) {
        var plan = bulkBomRepository.require(id);
        plan.reopen();
        return bulkBomRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public Page<BulkBom> query(BulkBomQuery query, Pageable pageable) {
        var filter = BulkBomFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return bulkBomRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBom addOrders(Long planId, List<Long> orderIds) {
        var plan = bulkBomRepository.require(planId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        plan.boundOrders(addedOrders);
        plan.tidy();
        bulkBomRepository.save(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBom removeOrders(Long planId, List<Long> orderIds) {
        var orders = bulkOrderRepository.findAllById(orderIds);
        var plan = bulkBomRepository.require(planId);

        for (BulkOrder order : orders) {
            boolean hasAnyMaterialSchedule = materialScheduleRepository.existsByBulkOrderId(order.getId());
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该订单已有物料正在采购，不可移除！");
            materialPlanManager.removeFor(order);
            plan.unboundOrder(order.getId());
        }

        plan.tidy();
        bulkBomRepository.save(plan);
        return plan;
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listAvailableOrders(Long planId) {
        var plan = bulkBomRepository.require(planId);
        return bulkOrderRepository.findOrdersForCustomer(plan.getCustomer().getId(), plan.getStyleNo(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .filter(bulkOrder -> Objects.isNull(bulkOrder.getBulkPlanId()))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listBoundOrders(Long planId) {
        var plan = bulkBomRepository.require(planId);
        return plan.getOrders();
    }

    @Transactional(readOnly = true)
    public List<MaterialPlan> listMaterialPlan(Long planId) {
        var plan = bulkBomRepository.require(planId);
        var materials = plan.getGroups().stream()
            .flatMap(bom -> bom.getMaterials().stream())
            .map(BulkMaterial::getId)
            .toList();
        if (materials.isEmpty()) {
            return List.of();
        }
        return materialPlanRepository.findAll().stream()
            .filter(p -> materials.contains(p.getBulkMaterialId()))
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomGroup createBom(Long planId) {
        var plan = bulkBomRepository.require(planId);
        var bom = plan.createBom();
        plan.tidy();
        bulkBomRepository.save(plan);
        return bom;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBomGroup saveBom(BulkBomGroupDto dto) {
        var plan = bulkBomRepository.require(dto.getPlanId());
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
        return bom;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBom(Long bomId) {
        var bom = bulkBomGroupRepository.require(bomId);
        AssertionUtils.mustNot(bom.isDefault(), "默认BOM不允许删除");

        bulkBomGroupRepository.delete(bom);
        bulkBomGroupRepository.flush();

        var plan = bom.getBulkBom();
        plan.tidy();
        bulkBomRepository.save(plan);
    }

}
