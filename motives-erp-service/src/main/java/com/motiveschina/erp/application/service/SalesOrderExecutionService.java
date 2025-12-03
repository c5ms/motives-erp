package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.query.SalesOrderExecutionQuery;
import com.motiveschina.erp.application.service.support.MaterialRequirementManager;
import com.motiveschina.erp.application.service.support.SalesOrderTemplate;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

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

    private final SalesOrderTemplate salesOrderTemplate;
    private final MaterialRequirementManager materialRequirementManager;

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution save(SalesOrderExecutionDto dto) {
        var execution = Optional.ofNullable(dto.getId())
            .map(salesOrderExecutionRepository::require)
            .orElseGet(SalesOrderExecution::new);

        var customer = customerRepository.require(dto.getCustomerId());
        execution.setCustomerId(customer.getId());

        execution.setStyleNo(dto.getStyleNo());
        execution.setName(dto.getName());
        execution.setRemark(dto.getRemark());

        if (execution.isNew()) {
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

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution addOrders(Long executionId, List<Long> orderIds) {
        var execution = salesOrderExecutionRepository.require(executionId);
        var addedOrders = salesOrderRepository.findAllById(orderIds);
        execution.addOrders(addedOrders);
        addedOrders.forEach(order -> order.bindExecution(executionId));
        salesOrderRepository.saveAll(addedOrders);

        var boundOrders = salesOrderRepository.findByExecutionId(execution.getId());
        // 更新预算状态
        execution.updateBudgetStatus(boundOrders);
        salesOrderExecutionRepository.save(execution);
        execution.getMaterials().forEach(materialRequirementManager::createFor);
        return execution;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution removeOrders(Long executionId, List<Long> orderIds) {
        var execution = salesOrderExecutionRepository.require(executionId);
        execution.removeOrders(orderIds);

        var removedOrders = salesOrderRepository.findAllById(orderIds);
        removedOrders.forEach(order -> order.unbindExecution(executionId));
        salesOrderRepository.saveAll(removedOrders);

        var boundOrders = salesOrderRepository.findByExecutionId(execution.getId());
        // 更新预算状态
        execution.updateBudgetStatus(boundOrders);
        salesOrderExecutionRepository.save(execution);
        execution.getMaterials().forEach(materialRequirementManager::createFor);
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

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution submit(Long id) {
        var execution = salesOrderExecutionRepository.require(id);
        execution.submit();
        execution.getMaterials().forEach(materialRequirementManager::createFor);
        return salesOrderExecutionRepository.save(execution);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SalesOrderMaterial> saveMaterials(Long executionId, List<SalesOrderMaterialDto> materialDtos) {
        var execution = salesOrderExecutionRepository.require(executionId);
        var saved = new ArrayList<SalesOrderMaterial>();
        for (SalesOrderMaterialDto dto : materialDtos) {
            var soMat = Optional.ofNullable(dto.getId())
                .flatMap(execution::findMaterial)
                .orElseGet(execution::createNewMaterial);
            salesOrderTemplate.merge(soMat, dto);
            salesOrderMaterialRepository.save(soMat);
            saved.add(soMat);
        }
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        salesOrderMaterialRepository.deleteAllByIdInBatch(materialIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderMaterial submitMaterial(Long materialId) {
        var material = salesOrderMaterialRepository.require(materialId);
        material.submit();
        salesOrderMaterialRepository.save(material);
        materialRequirementManager.createFor(material);
        return material;
    }


    @Transactional(rollbackFor = Exception.class)
    public SalesOrderMaterial revokeMaterial(Long materialId) {
        var material = salesOrderMaterialRepository.require(materialId);
        material.revoke();
        salesOrderMaterialRepository.save(material);
        materialRequirementManager.revokeFor(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchSaveBudget(Long executionId, List<SalesOrderDto> salesOrderDtoList) {
        if (CollectionUtils.isEmpty(salesOrderDtoList)){
            return;
        }

        for (SalesOrderDto dto : salesOrderDtoList) {
            var salesOrder = salesOrderRepository.require(dto.getId());
            var budgetDto = dto.getBudget();
            var budget = SalesOrderBudget.of(budgetDto.getProcessingFee(), budgetDto.getMaterialFee(), budgetDto.getShippingFee(), budgetDto.getManagementFee(), budgetDto.getOtherFee());
            salesOrder.setBudget(budget);
            // 校验SalesOrderBudget中的字段值 从而判断OrderBudgetStatus状态
            if (budgetDto.getProcessingFee() != null || budgetDto.getMaterialFee() != null ||
                budgetDto.getShippingFee() != null || budgetDto.getManagementFee() != null ||
                budgetDto.getOtherFee() != null) {
                salesOrder.setOrderBudgetStatus(OrderBudgetStatus.DRAFT);
            } else {
                salesOrder.setOrderBudgetStatus(OrderBudgetStatus.NONE);
            }
            salesOrderRepository.save(salesOrder);
        }

        var execution = salesOrderExecutionRepository.require(executionId);
        var boundOrders = salesOrderRepository.findByExecutionId(execution.getId());
        // 更新预算状态
        execution.updateBudgetStatus(boundOrders);
        salesOrderExecutionRepository.save(execution);

    }

}

