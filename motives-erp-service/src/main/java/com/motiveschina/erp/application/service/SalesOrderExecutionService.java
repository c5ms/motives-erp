package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.query.SalesOrderExecutionQuery;
import com.motiveschina.erp.application.service.support.MrpManager;
import com.motiveschina.erp.application.service.support.SalesOrderHandler;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalesOrderExecutionService {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderExecutionRepository salesOrderExecutionRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    private final SalesOrderHandler salesOrderHandler;
    private final MrpManager mrpManager;

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution save(SalesOrderExecutionDto dto) {
        var execution = Optional.ofNullable(dto.getId())
            .map(salesOrderExecutionRepository::require)
            .orElseGet(SalesOrderExecution::new);

        var customer = customerRepository.require(dto.getCustomerId());
        execution.setCustomerId(customer.getId());
        execution.setName(dto.getName());
        execution.setRemark(dto.getRemark());

        if (execution.isNew()) {
            execution.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER_EXECUTION));
            execution.setStyleNo(dto.getStyleNo());
            execution.setStatus(SalesOrderExecutionStatus.DRAFT);
        }

        return salesOrderExecutionRepository.save(execution);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var execution = salesOrderExecutionRepository.require(id);
        AssertionUtils.must(execution.getStatus() == SalesOrderExecutionStatus.DRAFT, SalesOrderExecution.INVALID_STATUS);
        salesOrderExecutionRepository.delete(execution);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution submit(Long id) {
        var execution = salesOrderExecutionRepository.require(id);
        execution.submit();
        return salesOrderExecutionRepository.save(execution);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution close(Long id) {
        var execution = salesOrderExecutionRepository.require(id);
        execution.close();
        return salesOrderExecutionRepository.save(execution);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution dirty(Long id) {
        var execution = salesOrderExecutionRepository.require(id);
        execution.pendingMrp();
        return salesOrderExecutionRepository.save(execution);
    }

    @Transactional(readOnly = true)
    public Page<SalesOrderExecution> query(SalesOrderExecutionQuery query, Pageable pageable) {
        var filter = SalesOrderExecutionFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return salesOrderExecutionRepository.query(filter, pageable);
    }


    // ===================================== 订单管理 ===============================================

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution addOrders(Long executionId, List<Long> orderIds) {
        var execution = salesOrderExecutionRepository.require(executionId);
        var addedOrders = salesOrderRepository.findAllById(orderIds);
        execution.addOrders(addedOrders);
        salesOrderExecutionRepository.save(execution);
        return execution;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution removeOrders(Long executionId, List<Long> orderIds) {
        var execution = salesOrderExecutionRepository.require(executionId);
        execution.removeOrders(orderIds);
        salesOrderExecutionRepository.save(execution);
        return execution;
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listAvailableOrders(Long executionId) {
        var execution = salesOrderExecutionRepository.require(executionId);
        return salesOrderRepository.findOrdersForCustomer(execution.getCustomerId(), execution.getStyleNo(), List.of(SalesOrderStatus.EFFECTIVE));
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listBoundOrders(Long executionId) {
        var execution = salesOrderExecutionRepository.require(executionId);
        return execution.getOrders();
    }

    // ===================================== 物料管理 ===============================================

    @Transactional(rollbackFor = Exception.class)
    public List<SalesOrderMaterial> saveMaterials(Long executionId, List<SalesOrderMaterialDto> materialDtos) {
        var execution = salesOrderExecutionRepository.require(executionId);
        var saved = new ArrayList<SalesOrderMaterial>();
        for (SalesOrderMaterialDto dto : materialDtos) {
            var soMat = Optional.ofNullable(dto.getId())
                .flatMap(execution::findMaterial)
                .orElseGet(execution::createNewMaterial);
            salesOrderHandler.merge(soMat, dto);
            salesOrderMaterialRepository.save(soMat);
            saved.add(soMat);
        }
        execution.pendingMrp();
        salesOrderExecutionRepository.save(execution);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = salesOrderMaterialRepository.findAllById(materialIds);
        salesOrderMaterialRepository.deleteAll(materials);
        var executionIds = materials.stream()
            .map(soMat -> soMat.getExecution().getId())
            .toList();
        var executions = salesOrderExecutionRepository.findAllById(executionIds);
        for (SalesOrderExecution execution : executions) {
            execution.pendingMrp();
            salesOrderExecutionRepository.save(execution);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderMaterial submitMaterial(Long materialId) {
        var material = salesOrderMaterialRepository.require(materialId);
        material.submit();
        salesOrderMaterialRepository.save(material);

        var execution = material.getExecution();
        execution.pendingMrp();
        salesOrderExecutionRepository.save(execution);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderMaterial revokeMaterial(Long materialId) {
        var material = salesOrderMaterialRepository.require(materialId);
        material.revoke();
        salesOrderMaterialRepository.save(material);

        var execution = material.getExecution();
        execution.pendingMrp();
        salesOrderExecutionRepository.save(execution);
        return material;
    }

    // ===================================== 预算管理 ===============================================
    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long executionId, List<BudgetSaveCommand> commands) {
        var execution = salesOrderExecutionRepository.require(executionId);

        for (BudgetSaveCommand command : commands) {
            var salesOrder = execution.findOrder(command.getSalesOrderId()).orElseThrow(SalesOrderExecution.NO_SUCH_ORDER::toException);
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
        //todo  预算设定的时候，调用一下这个有点鸡肋 没有生效意义, 预算总状态应该在触发最起码在提交触发？？
        execution.tidyState();
        salesOrderExecutionRepository.save(execution);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitBudgets(Long executionId) {
        var execution = salesOrderExecutionRepository.require(executionId);
        execution.submitBudgets();
        execution.tidyState();
        salesOrderExecutionRepository.save(execution);
    }

    // ===================================== 物料需求 ===============================================

    @Transactional(rollbackFor = Exception.class)
    public void calculateMaterialRequirements(Long executionId) {
        var execution = salesOrderExecutionRepository.require(executionId);
        for (SalesOrderMaterial material : execution.getMaterials()) {
            mrpManager.generateFor(material);
        }
        execution.completeMrp();
        salesOrderExecutionRepository.save(execution);
    }
}

