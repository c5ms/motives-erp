package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.query.BulkBudgetQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanRepository;
import com.motiveschina.erp.domain.bulk.budget.*;
import com.motiveschina.erp.domain.bulk.order.*;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkBudgetService {

    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkBudgetMaterialRepository bulkBudgetMaterialRepository;
    private final BulkBudgetItemRepository bulkBudgetItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final BulkPlanRepository bulkPlanRepository;
    private final MaterialPlanManager materialPlanManager;
    private final BulkMaterialRepository bulkMaterialRepository;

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
        var items = bulkBudgetItemRepository.findByBudgetId(id);
        budget.submit(items);
        for (BulkBudgetItem item : items) {
            bulkOrderRepository.save(item.getBulkOrder());
        }
        bulkBudgetRepository.save(budget);
        return budget;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget revoke(Long id) {
        var budget = bulkBudgetRepository.require(id);
        var items = bulkBudgetItemRepository.findByBudgetId(id);
        budget.revoke(items);
        for (BulkBudgetItem item : items) {
            bulkOrderRepository.save(item.getBulkOrder());
        }
        return bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long budgetId, List<BudgetSaveCommand> commands) {
        var budget = bulkBudgetRepository.require(budgetId);

        for (BudgetSaveCommand command : commands) {
            var itemDto = command.getItem();
            var existingItem = bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
                .filter(item -> Objects.equals(item.getId(), itemDto.getId()))
                .findFirst();

            BulkBudgetItem item;
            if (existingItem.isPresent()) {
                item = existingItem.get();
            } else {
                var order = bulkOrderRepository.require(itemDto.getBulkOrderId());
                item = new BulkBudgetItem();
                item.setBudget(budget);
                item.setBulkOrder(order);
            }

            item.setManagementFee(itemDto.getManagementFee());
            item.setOtherFee(itemDto.getOtherFee());
            item.setProcessingFee(itemDto.getProcessingFee());
            item.setShippingFee(itemDto.getShippingFee());
            item.setFabricFee(itemDto.getFabricFee());
            item.setAccessoryFee(itemDto.getAccessoryFee());
            item.setUnitPrice(item.getBulkOrder().getUnitPrice());
            item.calculate();

            bulkBudgetItemRepository.save(item);
        }
        bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget addOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        AssertionUtils.must(budget.getStatus() == BulkBudgetStatus.DRAFT || budget.getStatus() == BulkBudgetStatus.REVOKED, BulkBudget.INVALID_STATUS);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        var existingOrderIds = bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(item -> item.getBulkOrder().getId())
            .toList();
        for (BulkOrder order : addedOrders) {
            if (!existingOrderIds.contains(order.getId())) {
                order.setBulkBudgetId(budgetId);
                order.setBudgetStatus(BulkOrderBudgetStatus.DRAFT);
                bulkOrderRepository.save(order);

                var item = new BulkBudgetItem();
                item.setBudget(budget);
                item.setBulkOrder(order);
                item.setUnitPrice(order.getUnitPrice());
                bulkBudgetItemRepository.save(item);
            }
        }
        return bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget removeOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        var items = bulkBudgetItemRepository.findByBudgetId(budgetId);
        for (BulkBudgetItem item : items) {
            if (orderIds.contains(item.getBulkOrder().getId())) {
                var order = item.getBulkOrder();
                order.setBulkBudgetId(null);
                order.setBudgetStatus(BulkOrderBudgetStatus.PENDING);
                bulkOrderRepository.save(order);
                bulkBudgetItemRepository.delete(item);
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
        return bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(BulkBudgetItem::getBulkOrder)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkBudgetItem> listBudgetItems(Long budgetId) {
        return bulkBudgetItemRepository.findByBudgetId(budgetId);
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

            bulkBudgetMaterial.setMaterial(null);
            if (dto.getMaterialId() != null) {
                var material = materialRepository.require(dto.getMaterialId());
                bulkBudgetMaterial.setMaterial(material);
            }

            bulkBudgetMaterial.setCategory(dto.getCategory());
            bulkBudgetMaterial.setPart(dto.getPart());
            bulkBudgetMaterial.setType(dto.getType());
            bulkBudgetMaterial.setName(dto.getName());
            bulkBudgetMaterial.setRemark(dto.getRemark());
            bulkBudgetMaterial.setConsumption(dto.getConsumption());
            bulkBudgetMaterial.setLossRate(dto.getLossRate());
            bulkBudgetMaterial.setUnitPrice(dto.getUnitPrice());
            bulkBudgetMaterial.setOrderIds(dto.getOrderIds() != null ? dto.getOrderIds() : new ArrayList<>());

            bulkBudgetMaterial.tidy();
            bulkBudgetMaterialRepository.save(bulkBudgetMaterial);
            saved.add(bulkBudgetMaterial);
        }

        // 更新预算的总面料费和辅料费
        budget.tidy();
        bulkBudgetRepository.save(budget);
        return saved;
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = bulkBudgetMaterialRepository.findAllById(materialIds);
        BulkBudget budget = null;
        for (BulkBudgetMaterial material : materials) {
            budget = material.getBudget();
            bulkBudgetMaterialRepository.delete(material);
        }
        if (budget != null) {
            bulkBudgetMaterialRepository.flush();
            // 更新预算的总面料费和辅料费
            budget.tidy();
            bulkBudgetRepository.save(budget);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public List<BulkBudgetMaterial> importFromBom(Long budgetId) {
        var budget = bulkBudgetRepository.require(budgetId);

        var orders = bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(BulkBudgetItem::getBulkOrder)
            .toList();

        budget.getMaterials().clear();

        var plans = bulkPlanRepository.findByOrdersIn(orders);
        var planMaterials = bulkMaterialRepository.findByPlanIn(plans);
        var saved = new ArrayList<BulkBudgetMaterial>();

        for (BulkMaterial planMaterial : planMaterials) {
            for (BulkOrder order : orders) {
                for (BulkOrderItem item : order.getItems()) {
                    materialPlanManager.getActuallyMaterial(planMaterial, item).map(am -> {
                            var bulkBudgetMaterial = new BulkBudgetMaterial()
                                .setMaterial(am.material())
                                .setConsumption(am.consumption())
                                .setLossRate(am.lossRate())
                                .setName(planMaterial.getName())
                                .setPart(planMaterial.getPart())
                                .setCategory(planMaterial.getCategory())
                                .setType(planMaterial.getType())
                                .setStyleNo(budget.getStyleNo())
                                .setRemark(planMaterial.getRemark())
                                .setUnitPrice(am.material().getPurchasePrice());
                            bulkBudgetMaterial.setBudget( budget);
                            bulkBudgetMaterial.getOrderIds().add(order.getId());
                            bulkBudgetMaterial.tidy();
                            return bulkBudgetMaterial;
                        })
                        .ifPresent(saved::add);
                }
            }
        }

        // 对导入的预算物料，根据物料id和部位还有name，进行merge，避免重复，merge的时候主要是合并orderid
        var itemGroup = saved.stream()
            .collect(java.util.stream.Collectors.groupingBy(BulkBudgetMaterial::buildGroupKey));

        var mergedMaterials = new ArrayList<BulkBudgetMaterial>();
        for (var entry : itemGroup.entrySet()) {
            var materials = entry.getValue();
            if (materials.isEmpty()) {
                continue;
            }

            // 使用第一个物料作为基础，合并其他物料
            var merged = materials.get(0);
            for (int i = 1; i < materials.size(); i++) {
                merged.mergeFrom(materials.get(i));
            }

            merged.tidy();
            mergedMaterials.add(merged);
        }

        // 清空之前的物料，添加合并后的物料
        budget.getMaterials().clear();
        budget.getMaterials().addAll(mergedMaterials);


        budget.tidy();
        bulkBudgetRepository.save(budget);

        return mergedMaterials;
    }

}

