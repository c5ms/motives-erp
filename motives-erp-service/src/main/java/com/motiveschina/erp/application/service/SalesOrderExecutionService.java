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

        for (SalesOrderMaterialDto materialDto : materialDtos) {
            var material = Optional.ofNullable(materialDto.getId())
                .flatMap(execution::findMaterial)
                .orElseGet(execution::createNewMaterial);

            material.setCategory(materialDto.getCategory());
            material.setPart(materialDto.getPart());
            material.setMaterialId(materialDto.getMaterialId());
            
            if (materialDto.getMaterialId() != null && !materialDto.getMaterialId().isEmpty()) {
                try {
                    Long materialId = Long.parseLong(materialDto.getMaterialId());
                    materialRepository.findById(materialId).ifPresent(m -> {
                        material.setSubcategory(m.getSubcategory());
                    });
                } catch (NumberFormatException e) {
                }
            } else {
                material.setSubcategory(materialDto.getSubcategory());
            }
            material.setSpecification(materialDto.getSpecification());
            material.setComposition(materialDto.getComposition());
            material.setWidth(materialDto.getWidth());
            material.setGramWeight(materialDto.getGramWeight());
            material.setUnit(materialDto.getUnit());
            material.setAcquireType(materialDto.getAcquireType());
            material.setOrderId(materialDto.getOrderId());
            material.setBudgetPrice(materialDto.getBudgetPrice());
            material.setIsOverBudget(materialDto.getIsOverBudget());
            material.setRemark(materialDto.getRemark());
            material.setProgress(materialDto.getProgress());
            material.setStatus(materialDto.getStatus());
            material.setConsumption(materialDto.getConsumption());
            material.setIsColorSeparated(materialDto.getIsColorSeparated());
            material.setIsSizeSeparated(materialDto.getIsSizeSeparated());
            material.setIsConsumptionSeparated(materialDto.getIsConsumptionSeparated());
            material.setLossRate(materialDto.getLossRate());
            material.setDemandQty(materialDto.getDemandQty());
            material.setSortNum(materialDto.getSortNum());
            material.setColors(materialDto.getColors());
            material.setSizes(materialDto.getSizes());
            material.setConsumptions(materialDto.getConsumptions());

            saved.add(material);
            salesOrderMaterialRepository.save(material);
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

