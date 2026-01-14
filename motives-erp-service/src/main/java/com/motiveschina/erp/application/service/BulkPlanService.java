package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkPlanDto;
import com.motiveschina.erp.application.model.query.BulkPlanQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterial;
import com.motiveschina.erp.domain.plan.bulk.BulkPlan;
import com.motiveschina.erp.domain.plan.bulk.BulkPlanFilter;
import com.motiveschina.erp.domain.plan.bulk.BulkPlanRepository;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkPlanService {

    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkPlanRepository bulkPlanRepository;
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
        plan.setConfigByOrder(dto.getConfigByOrder() != null && dto.getConfigByOrder());
        plan.setConfigByColor(dto.getConfigByColor() != null && dto.getConfigByColor());
        plan.setConfigBySize(dto.getConfigBySize() != null && dto.getConfigBySize());
        plan.setConsumptionSeparated(dto.getIsConsumptionSeparated() != null && dto.getIsConsumptionSeparated());

        if (plan.isNew()) {
            plan.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER_PLAN));
            plan.setStyleNo(dto.getStyleNo());
            plan.setStatus(BulkPlanStatus.DRAFT);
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
        return bulkOrderRepository.findOrdersForCustomer(plan.getCustomer().getId(), plan.getStyleNo(), List.of(BulkOrderStatus.EFFECTIVE));
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listBoundOrders(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        return plan.getOrders();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long planId, List<BudgetSaveCommand> commands) {
        var plan = bulkPlanRepository.require(planId);
        for (BudgetSaveCommand command : commands) {
            plan.findBoundOrder(command.getBulkOrderId()).ifPresent(bulkOrder -> {
                var budgetDto = command.getBudget();
                var budget = BulkOrderBudget.builder()
                    .managementFee(budgetDto.getManagementFee())
                    .otherFee(budgetDto.getOtherFee())
                    .processingFee(budgetDto.getProcessingFee())
                    .shippingFee(budgetDto.getShippingFee())
                    .unitPrice(bulkOrder.getUnitPrice())
                    .build();
                bulkOrder.applyBudget(budget);
                bulkOrder.tidyState();
                bulkOrderRepository.save(bulkOrder);
            });
        }
        plan.tidyBudgetStatus();
        bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitBudgets(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        plan.submitBudgets();
        bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitMaterials(Long planId) {
        var plan = bulkPlanRepository.require(planId);

        for (BulkMaterial material : plan.getMaterials()) {
            for (BulkOrder order : plan.getOrders()) {
                materialPlanManager.createFor(material, order);
            }
        }

        plan.submitMaterials();
        bulkPlanRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public List<MaterialPlan> listMaterialPlan(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        var materials = plan.getMaterials().stream()
            .map(BulkMaterial::getId)
            .toList();
        if (materials.isEmpty()) {
            return List.of();
        }
        return materialPlanRepository.findAll().stream()
            .filter(p -> materials.contains(p.getBulkMaterialId()))
            .toList();
    }

}
