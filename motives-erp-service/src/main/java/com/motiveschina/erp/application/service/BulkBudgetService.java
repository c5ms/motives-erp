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
        budget.setDetailMode(dto.getDetailMode() != null && dto.getDetailMode());

        if (!budget.isDetailMode()) {
            budget.setFabricFee(dto.getFabricFee());
            budget.setAccessoryFee(dto.getAccessoryFee());
        }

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
        budget.submit();
        bulkBudgetRepository.save(budget);
        return budget;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long budgetId, List<BudgetSaveCommand> commands) {
        var budget = bulkBudgetRepository.require(budgetId);

        for (BudgetSaveCommand command : commands) {
            budget.findOrder(command.getBulkOrderId()).ifPresent(order -> {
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
        for (BulkOrder order : addedOrders) {
            if (!budget.getOrders().contains(order)) {
                budget.getOrders().add(order);
            }
        }
        return bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget removeOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        budget.getOrders().removeIf(order -> orderIds.contains(order.getId()));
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
        var budget = bulkBudgetRepository.require(budgetId);
        return budget.getOrders();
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
        AssertionUtils.must(budget.isDetailMode(), () -> new IllegalArgumentException("预算单未启用详情模式"));

        var saved = new ArrayList<BulkBudgetMaterial>();
        for (BulkBudgetMaterialDto dto : materialDtos) {
            var bulkBudgetMaterial = Optional.ofNullable(dto.getId())
                .flatMap(budget::findMaterial)
                .orElseGet(budget::createNewMaterial);
            bulkBudgetMaterial.setStyleNo(budget.getStyleNo());

            if (dto.getMaterialId() != null) {
                var material = materialRepository.require(dto.getMaterialId());
                bulkBudgetMaterial.setMaterial(material);
                bulkBudgetMaterial.setType(material.getType());
            } else {
                bulkBudgetMaterial.setMaterial(null);
                bulkBudgetMaterial.setType(dto.getType());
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

