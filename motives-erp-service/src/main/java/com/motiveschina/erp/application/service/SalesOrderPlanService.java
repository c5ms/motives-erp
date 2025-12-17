package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.dto.SalesOrderPlanDto;
import com.motiveschina.erp.application.model.query.SalesOrderPlanQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalesOrderPlanService {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderPlanRepository salesOrderPlanRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    private final SalesOrderMaterialHandler salesOrderMaterialHandler;
    private final MaterialPlanManager materialPlanManager;
    private final MaterialPlanRepository materialPlanRepository;
    private final ProductionPlanManager productionPlanManager;
    private final DeliveryPlanManager deliveryPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderPlan save(SalesOrderPlanDto dto) {
        var plan = Optional.ofNullable(dto.getId())
            .map(salesOrderPlanRepository::require)
            .orElseGet(SalesOrderPlan::new);

        var customer = customerRepository.require(dto.getCustomerId());
        plan.setCustomer(customer);
        plan.setName(dto.getName());
        plan.setRemark(dto.getRemark());

        if (plan.isNew()) {
            plan.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER_PLAN));
            plan.setStyleNo(dto.getStyleNo());
            plan.setStatus(SalesOrderPlanStatus.DRAFT);
        }

        return salesOrderPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var plan = salesOrderPlanRepository.require(id);
        AssertionUtils.must(plan.getStatus() == SalesOrderPlanStatus.DRAFT, SalesOrderPlan.INVALID_STATUS);
        salesOrderPlanRepository.delete(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderPlan submit(Long id) {
        var plan = salesOrderPlanRepository.require(id);
        plan.submit();
        return salesOrderPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderPlan close(Long id) {
        var plan = salesOrderPlanRepository.require(id);
        plan.close();
        return salesOrderPlanRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public Page<SalesOrderPlan> query(SalesOrderPlanQuery query, Pageable pageable) {
        var filter = SalesOrderPlanFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return salesOrderPlanRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderPlan addOrders(Long planId, List<Long> orderIds) {
        var plan = salesOrderPlanRepository.require(planId);
        var addedOrders = salesOrderRepository.findAllById(orderIds);
        plan.addOrders(addedOrders);
        salesOrderPlanRepository.save(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderPlan removeOrders(Long planId, List<Long> orderIds) {
        var orders = salesOrderRepository.findAllById(orderIds);
        for (SalesOrder order : orders) {
            AssertionUtils.mustNot(materialPlanManager.hasAnyFulfills(order), SalesOrderMaterial.INVALID_STATUS.message("该订单的物料已采购，无法从计划中移除"));
        }

        var plan = salesOrderPlanRepository.require(planId);
        plan.removeOrders(orderIds);
        salesOrderPlanRepository.save(plan);

        return plan;
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listAvailableOrders(Long planId) {
        var plan = salesOrderPlanRepository.require(planId);
        return salesOrderRepository.findOrdersForCustomer(plan.getCustomer().getId(), plan.getStyleNo(), List.of(SalesOrderStatus.EFFECTIVE));
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listBoundOrders(Long planId) {
        var plan = salesOrderPlanRepository.require(planId);
        return plan.getOrders();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SalesOrderMaterial> saveMaterials(Long planId, List<SalesOrderMaterialDto> materialDtos) {
        var plan = salesOrderPlanRepository.require(planId);
        var saved = new ArrayList<SalesOrderMaterial>();
        var sortNum = 1;
        for (SalesOrderMaterialDto dto : materialDtos) {
            var soMat = Optional.ofNullable(dto.getId())
                .flatMap(plan::findMaterial)
                .orElseGet(plan::createNewMaterial);
            soMat.setStyleNo(plan.getStyleNo());
            soMat.setSortNum(sortNum);
            salesOrderMaterialHandler.merge(soMat, dto);
            salesOrderMaterialRepository.save(soMat);
            saved.add(soMat);
        }
        salesOrderPlanRepository.save(plan);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = salesOrderMaterialRepository.findAllById(materialIds);

        for (SalesOrderMaterial material : materials) {
            AssertionUtils.must(material.getStatus() == SalesOrderMaterialStatus.DRAFT, SalesOrderMaterial.INVALID_STATUS.message("只有草稿状态的物料才可以删除"));
            AssertionUtils.mustNot(materialPlanManager.hasAnyFulfills(material), SalesOrderMaterial.INVALID_STATUS.message("物料已采购，无法删除"));
            salesOrderMaterialRepository.delete(material);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderMaterial submitMaterial(Long materialId) {
        var material = salesOrderMaterialRepository.require(materialId);
        material.submit();

        var orders = material.getPlan().getOrders();
        var materialPlans = materialPlanManager.generateFor(material, orders);
        material.updateProgress(materialPlans);

        AssertionUtils.must(material.getDemandQty().compareTo(BigDecimal.ZERO) > 0, SalesOrderMaterial.INVALID_STATUS.message("没有计算出任何物料的需求量"));

        salesOrderMaterialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderMaterial revokeMaterial(Long materialId) {
        var material = salesOrderMaterialRepository.require(materialId);
        AssertionUtils.mustNot(materialPlanManager.hasAnyFulfills(material), SalesOrderMaterial.INVALID_STATUS.message("物料已采购，无法撤销"));
        material.revoke();

        var orders = material.getPlan().getOrders();
        var materialPlans = materialPlanManager.generateFor(material, orders);
        material.updateProgress(materialPlans);

        salesOrderMaterialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long planId, List<BudgetSaveCommand> commands) {
        var plan = salesOrderPlanRepository.require(planId);

        for (BudgetSaveCommand command : commands) {
            var salesOrder = plan.findOrder(command.getSalesOrderId()).orElseThrow(SalesOrderPlan.NO_SUCH_ORDER::toException);
            var budgetDto = command.getBudget();
            var budget = SalesOrderBudget.builder()
                .managementFee(budgetDto.getManagementFee())
                .materialFee(budgetDto.getMaterialFee())
                .otherFee(budgetDto.getOtherFee())
                .processingFee(budgetDto.getProcessingFee())
                .shippingFee(budgetDto.getShippingFee())
                .unitPrice(salesOrder.getUnitPrice())
                .build();
            salesOrder.applyBudget(budget);
            salesOrder.tidyState();
            salesOrderRepository.save(salesOrder);
        }
        plan.tidyState();
        salesOrderPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitBudgets(Long planId) {
        var plan = salesOrderPlanRepository.require(planId);
        plan.submitBudgets();
        plan.tidyState();
        salesOrderPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitMaterialPlan(Long planId) {
        var plan = salesOrderPlanRepository.require(planId);
        var orders = plan.getOrders();
        for (SalesOrderMaterial material : plan.getMaterials()) {
            var plans = materialPlanManager.generateFor(material, orders);
            material.updateProgress(plans);
        }
        plan.submitMaterialPlan();
        salesOrderPlanRepository.save(plan);
    }


    @Transactional(rollbackFor = Exception.class)
    public void submitProductionPlan(Long planId) {
        var plan = salesOrderPlanRepository.require(planId);
        for (SalesOrder order : plan.getOrders()) {
            productionPlanManager.planFor(order);
            deliveryPlanManager.planFor(order);
        }
        plan.submitProductionPlan();
        salesOrderPlanRepository.save(plan);
    }

    public List<MaterialPlan> listMaterialPlan(Long planId) {
        var plan = salesOrderPlanRepository.require(planId);
        var materials = plan.getMaterials().stream()
            .map(SalesOrderMaterial::getId)
            .toList();
        return materialPlanRepository.findBySalesOrderMaterialIdIn(materials);
    }


}
