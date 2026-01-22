package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.bulk.bom.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkPlanDto;
import com.motiveschina.erp.application.model.query.BulkPlanQuery;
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
public class BulkPlanService {

    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkPlanRepository bulkPlanRepository;
    private final BulkBomRepository bulkBomRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    private final MaterialPlanManager materialPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan save(BulkPlanDto dto) {
        var plan = Optional.ofNullable(dto.getId())
            .map(bulkPlanRepository::require)
            .orElseGet(BulkPlan::new);

        var customer = customerRepository.require(dto.getCustomerId());
        plan.setCustomer(customer);
        plan.setName(dto.getName());
        plan.setRemark(dto.getRemark());

        if (plan.isNew()) {
            plan.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER_PLAN));
            plan.setStyleNo(dto.getStyleNo());
            plan.setStatus(BulkPlanStatus.DRAFT);
            plan.createBom(true);
        }

        plan.tidy();
        return bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var plan = bulkPlanRepository.require(id);
        AssertionUtils.must(plan.getStatus() == BulkPlanStatus.DRAFT, "非草稿状态不允许删除");
        bulkPlanRepository.delete(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan submit(Long id) {
        var plan = bulkPlanRepository.require(id);
        plan.submit();
        return bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan close(Long id) {
        var plan = bulkPlanRepository.require(id);
        plan.close();
        return bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan reopen(Long id) {
        var plan = bulkPlanRepository.require(id);
        plan.reopen();
        return bulkPlanRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public Page<BulkPlan> query(BulkPlanQuery query, Pageable pageable) {
        var filter = BulkPlanFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return bulkPlanRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan addOrders(Long planId, List<Long> orderIds) {
        var plan = bulkPlanRepository.require(planId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        plan.boundOrders(addedOrders);
        plan.tidy();
        bulkPlanRepository.save(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan removeOrders(Long planId, List<Long> orderIds) {
        var orders = bulkOrderRepository.findAllById(orderIds);
        var plan = bulkPlanRepository.require(planId);

        for (BulkOrder order : orders) {
            boolean hasAnyMaterialSchedule = materialScheduleRepository.existsByBulkOrderId(order.getId());
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该订单已有物料正在采购，不可移除！");
            materialPlanManager.removeFor(order);
            plan.unboundOrder(order.getId());
        }

        plan.tidy();
        bulkPlanRepository.save(plan);
        return plan;
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listAvailableOrders(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        return bulkOrderRepository.findOrdersForCustomer(plan.getCustomer().getId(), plan.getStyleNo(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .filter(bulkOrder -> Objects.isNull(bulkOrder.getBulkPlanId()))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listBoundOrders(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        return plan.getOrders();
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitMaterials(Long planId) {
        var plan = bulkPlanRepository.require(planId);

        for (BulkBom bom : plan.getBoms()) {
            for (BulkMaterial material : bom.getMaterials()) {
                for (BulkOrder order : plan.getOrders()) {
                    materialPlanManager.requestFor(material, order);
                }
            }
        }

        plan.submitMaterials();
        bulkPlanRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public List<MaterialPlan> listMaterialPlan(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        var materials = plan.getBoms().stream()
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
    public BulkBom createBom(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        var bom = plan.createBom();
        plan.tidy();
        bulkPlanRepository.save(plan);
        return bom;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBom saveBom(BulkBomDto dto) {
        var plan = bulkPlanRepository.require(dto.getPlanId());
        var bom = plan.getBoms().stream()
            .filter(b -> b.hasTheSameId(dto.getId()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("BOM不存在"));

        bom.setConfigByOrder(dto.getConfigByOrder() != null && dto.getConfigByOrder());
        bom.setConfigByColor(dto.getConfigByColor() != null && dto.getConfigByColor());
        bom.setConfigBySize(dto.getConfigBySize() != null && dto.getConfigBySize());
        bom.setConsumptionSeparated(dto.getIsConsumptionSeparated() != null && dto.getIsConsumptionSeparated());

        plan.tidy();
        bulkPlanRepository.save(plan);
        return bom;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBom(Long bomId) {
        var bom = bulkBomRepository.require(bomId);
        AssertionUtils.mustNot(bom.isDefault(), "默认BOM不允许删除");
        
        bulkBomRepository.delete(bom);
        bulkBomRepository.flush();

        var plan = bom.getBulkPlan();
        plan.tidy();
        bulkPlanRepository.save(plan);
    }

}
