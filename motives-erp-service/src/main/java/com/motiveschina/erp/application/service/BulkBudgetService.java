package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.query.BulkBudgetQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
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
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkBudgetService {

    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkBudgetMaterialRepository bulkBudgetMaterialRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget save(BulkBudgetDto dto) {
        var budget = Optional.ofNullable(dto.getId())
            .map(bulkBudgetRepository::require)
            .orElseGet(BulkBudget::new);

        var customer = customerRepository.require(dto.getCustomerId());
        budget.setCustomer(customer);
        budget.setStyleNo(dto.getStyleNo());
        budget.setRemark(dto.getRemark());

        if (budget.isNew()) {
            budget.setNo(ServiceUtils.nextNo(NoType.BULK_BUDGET));
            budget.setStatus(BulkBudgetStatus.DRAFT);
        }

        return bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var budget = bulkBudgetRepository.require(id);
        AssertionUtils.must(budget.getStatus() == BulkBudgetStatus.DRAFT, BulkBudget.INVALID_STATUS);
        bulkBudgetRepository.delete(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget submit(Long id) {
        var budget = bulkBudgetRepository.require(id);
        var orders = bulkOrderRepository.findByBulkBudgetId(id);
        budget.submit(orders);
        bulkBudgetRepository.save(budget);
        return budget;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long budgetId, List<BudgetSaveCommand> commands) {
        var budget = bulkBudgetRepository.require(budgetId);
        var orders = bulkOrderRepository.findByBulkBudgetId(budgetId);

        for (BudgetSaveCommand command : commands) {
            orders.stream()
                .filter(order -> Objects.equals(order.getId(), command.getBulkOrderId()))
                .findFirst()
                .ifPresent(order -> {
                    var budgetDto = command.getBudget();
                    var orderBudget = BulkOrderBudget.builder()
                        .managementFee(budgetDto.getManagementFee())
                        .otherFee(budgetDto.getOtherFee())
                        .processingFee(budgetDto.getProcessingFee())
                        .shippingFee(budgetDto.getShippingFee())
                        .fabricFee(budgetDto.getFabricFee())
                        .accessoryFee(budgetDto.getAccessoryFee())
                        .unitPrice(order.getUnitPrice())
                        .build();
                    order.applyBudget(orderBudget);
                    order.tidyState();
                    bulkOrderRepository.save(order);
                });
        }
        bulkBudgetRepository.save(budget);
    }



    @Transactional(rollbackFor = Exception.class)
    public BulkBudget addOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        var existingOrderIds = bulkOrderRepository.findByBulkBudgetId(budgetId).stream()
            .map(BulkOrder::getId)
            .toList();
        for (BulkOrder order : addedOrders) {
            if (!existingOrderIds.contains(order.getId())) {
                order.setBulkBudgetId(budgetId);
                bulkOrderRepository.save(order);
            }
        }
        return bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget removeOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        var orders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : orders) {
            if (Objects.equals(order.getBulkBudgetId(), budgetId)) {
                order.setBulkBudgetId(null);
                bulkOrderRepository.save(order);
            }
        }
        return bulkBudgetRepository.save(budget);
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listAvailableOrders(Long budgetId) {
        var budget = bulkBudgetRepository.require(budgetId);
        return bulkOrderRepository.findOrdersForCustomer(budget.getCustomer().getId(), budget.getStyleNo(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .filter(bulkOrder -> Objects.isNull(bulkOrder.getBulkBudgetId()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listBoundOrders(Long budgetId) {
        return bulkOrderRepository.findByBulkBudgetId(budgetId);
    }

    @Transactional(readOnly = true)
    public Page<BulkBudget> query(BulkBudgetQuery query, Pageable pageable) {
        var filter = BulkBudgetFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .status(query.getStatus())
            .build();
        return bulkBudgetRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkBudgetMaterial> saveMaterials(Long budgetId, List<BulkBudgetMaterialDto> materialDtos) {
        var budget = bulkBudgetRepository.require(budgetId);

        var saved = new ArrayList<BulkBudgetMaterial>();
        for (BulkBudgetMaterialDto dto : materialDtos) {
            var bulkBudgetMaterial = Optional.ofNullable(dto.getId())
                .flatMap(budget::findMaterial)
                .orElseGet(budget::createNewMaterial);
            bulkBudgetMaterial.setStyleNo(budget.getStyleNo());

            if (dto.getMaterialId() != null) {
                var material = materialRepository.require(dto.getMaterialId());
                bulkBudgetMaterial.setMaterial(material);
            } else {
                bulkBudgetMaterial.setMaterial(null);
            }

            bulkBudgetMaterial.setCategory(dto.getCategory());
            bulkBudgetMaterial.setPart(dto.getPart());
            bulkBudgetMaterial.setSpecification(dto.getSpecification());
            bulkBudgetMaterial.setComposition(dto.getComposition());
            bulkBudgetMaterial.setWidth(dto.getWidth());
            bulkBudgetMaterial.setWeight(dto.getWeight());
            bulkBudgetMaterial.setUnit(dto.getUnit());
            bulkBudgetMaterial.setRemark(dto.getRemark());
            bulkBudgetMaterial.setAmount(dto.getAmount());

            bulkBudgetMaterialRepository.save(bulkBudgetMaterial);
            saved.add(bulkBudgetMaterial);
        }

        budget.calculateFeesFromMaterials();
        bulkBudgetRepository.save(budget);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = bulkBudgetMaterialRepository.findAllById(materialIds);
        for (BulkBudgetMaterial material : materials) {
            var budget = material.getBudget();
            bulkBudgetMaterialRepository.delete(material);
            budget.calculateFeesFromMaterials();
            bulkBudgetRepository.save(budget);
        }
    }

}

