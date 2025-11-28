package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.SalesOrderExecutionSaveCommand;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.query.SalesOrderExecutionQuery;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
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
    private final MaterialRepository materialRepository;

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution save(SalesOrderExecutionSaveCommand command) {
        var execution = Optional.ofNullable(command.getId())
            .map(salesOrderExecutionRepository::require)
            .orElseGet(SalesOrderExecution::new);

        var customer = customerRepository.require(command.getCustomerId());
        execution.setCustomerId(customer.getId());

        execution.setStyleNo(command.getStyleNo());
        execution.setName(command.getName());
        execution.setRemark(command.getRemark());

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
        var orders = salesOrderRepository.findAllById(orderIds);
        orders.forEach(order -> order.bindExecution(executionId));
        salesOrderRepository.saveAll(orders);
        return execution;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution removeOrders(Long executionId, List<Long> orderIds) {
        var execution = salesOrderExecutionRepository.require(executionId);
        var orders = salesOrderRepository.findAllById(orderIds);
        orders.forEach(order -> order.unbindExecution(executionId));
        salesOrderRepository.saveAll(orders);
        return execution;
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listAvailableOrders(Long executionId) {
        var execution = salesOrderExecutionRepository.require(executionId);
        return salesOrderRepository.findOrdersForCustomer(execution.getCustomerId(), List.of(SalesOrderStatus.EFFECTIVE));
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listBoundOrders(Long executionId) {
        return salesOrderRepository.findByExecutionId(executionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrderExecution submit(Long id) {
        var execution = salesOrderExecutionRepository.require(id);
        execution.submit();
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

            var material = materialRepository.require(dto.getMaterialId());

            soMat.setCategory(dto.getCategory());
            soMat.setPart(dto.getPart());
            soMat.setMaterialId(dto.getMaterialId());
            soMat.setSubcategory(material.getSubcategory());
            soMat.setSpecification(dto.getSpecification());
            soMat.setComposition(dto.getComposition());
            soMat.setWidth(dto.getWidth());
            soMat.setGramWeight(dto.getGramWeight());
            soMat.setUnit(dto.getUnit());
            soMat.setAcquireType(dto.getAcquireType());
            soMat.setOrderId(dto.getOrderId());
            soMat.setBudgetPrice(dto.getBudgetPrice());
            soMat.setIsOverBudget(dto.getIsOverBudget());
            soMat.setRemark(dto.getRemark());
            soMat.setProgress(dto.getProgress());
            soMat.setStatus(dto.getStatus());
            soMat.setConsumption(dto.getConsumption());
            soMat.setIsColorSeparated(dto.getIsColorSeparated());
            soMat.setIsSizeSeparated(dto.getIsSizeSeparated());
            soMat.setIsConsumptionSeparated(dto.getIsConsumptionSeparated());
            soMat.setLossRate(dto.getLossRate());
            soMat.setDemandQty(dto.getDemandQty());
            soMat.setSortNum(dto.getSortNum());
            soMat.setColors(dto.getColors());
            soMat.setSizes(dto.getSizes());
            soMat.setConsumptions(dto.getConsumptions());

            saved.add(soMat);
            salesOrderMaterialRepository.save(soMat);
        }

        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(Long executionId, List<Long> materialIds) {
        var execution = salesOrderExecutionRepository.require(executionId);
        var materialsToDelete = execution.getMaterials().stream()
            .filter(m -> materialIds.contains(m.getId()))
            .toList();
        salesOrderMaterialRepository.deleteAll(materialsToDelete);
    }
}

