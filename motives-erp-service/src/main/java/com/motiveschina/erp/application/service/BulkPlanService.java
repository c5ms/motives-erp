package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkPlanDto;
import com.motiveschina.erp.application.model.query.BulkPlanQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkPlanService {

    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkPlanRepository bulkPlanRepository;
    private final BulkMaterialRepository bulkMaterialRepository;

    private final MaterialRepository materialRepository;
    private final MaterialPlanManager materialPlanManager;
    private final MaterialPlanRepository materialPlanRepository;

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
        }

        return bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var plan = bulkPlanRepository.require(id);
        AssertionUtils.must(plan.getStatus() == BulkPlanStatus.DRAFT, BulkPlan.INVALID_STATUS);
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
        plan.addOrders(addedOrders);
        bulkPlanRepository.save(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkPlan removeOrders(Long planId, List<Long> orderIds) {
        var plan = bulkPlanRepository.require(planId);
        plan.removeOrders(orderIds);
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
    public List<BulkMaterial> saveMaterials(Long planId, List<BulkMaterialDto> materialDtos) {
        var plan = bulkPlanRepository.require(planId);
        var saved = new ArrayList<BulkMaterial>();
        var sortNum = 1;
        for (BulkMaterialDto dto : materialDtos) {
            var bulkMaterial = Optional.ofNullable(dto.getId())
                .flatMap(plan::findMaterial)
                .orElseGet(plan::createNewMaterial);
            bulkMaterial.setStyleNo(plan.getStyleNo());
            bulkMaterial.setSortNum(sortNum);

            var material = materialRepository.require(dto.getMaterialId());

            bulkMaterial.setCategory(dto.getCategory());
            bulkMaterial.setPart(dto.getPart());
            bulkMaterial.setMaterialId(dto.getMaterialId());
            bulkMaterial.setType(material.getType());
            bulkMaterial.setSpecification(dto.getSpecification());
            bulkMaterial.setComposition(dto.getComposition());
            bulkMaterial.setWidth(dto.getWidth());
            bulkMaterial.setGramWeight(dto.getGramWeight());
            bulkMaterial.setUnit(dto.getUnit());
            bulkMaterial.setAcquireType(dto.getAcquireType());
            bulkMaterial.setOrderId(dto.getOrderId());
            bulkMaterial.setBudgetPrice(dto.getBudgetPrice());
            bulkMaterial.setOverBudget(Boolean.TRUE.equals(dto.getIsOverBudget()));
            bulkMaterial.setRemark(dto.getRemark());
            bulkMaterial.setProgress(dto.getProgress());
            bulkMaterial.setConsumption(dto.getConsumption());
            bulkMaterial.setColorSeparated(Boolean.TRUE.equals(dto.getIsColorSeparated()));
            bulkMaterial.setSizeSeparated(Boolean.TRUE.equals(dto.getIsSizeSeparated()));
            bulkMaterial.setConsumptionSeparated(Boolean.TRUE.equals(dto.getIsConsumptionSeparated()));
            bulkMaterial.setLossRate(dto.getLossRate());
            bulkMaterial.setSortNum(dto.getSortNum());
            bulkMaterial.setColor(dto.getColor());
            bulkMaterial.setSize(dto.getSize());
            bulkMaterial.setColors(CollectionUtils.emptyIfNull(dto.getColors()).stream()
                .map(colorDto -> {
                    var color = new BulkMaterialColor();
                    color.setGarmentColor(colorDto.getGarmentColor());
                    color.setMaterialColor(colorDto.getMaterialColor());
                    return color;
                })
                .collect(Collectors.toList()));
            bulkMaterial.setSizes(CollectionUtils.emptyIfNull(dto.getSizes()).stream()
                .map(sizeDto -> {
                    var size = new BulkMaterialSize();
                    size.setGarmentSize(sizeDto.getGarmentSize());
                    size.setMaterialSize(sizeDto.getMaterialSize());
                    return size;
                })
                .collect(Collectors.toList()));
            bulkMaterial.setConsumptions(CollectionUtils.emptyIfNull(dto.getConsumptions()).stream()
                .map(consumptionDto -> {
                    var consumption = new BulkMaterialConsumption();
                    consumption.setGarmentSize(consumptionDto.getGarmentSize());
                    consumption.setMaterialConsumption(consumptionDto.getMaterialConsumption());
                    return consumption;
                })
                .collect(Collectors.toList()));

            bulkMaterialRepository.save(bulkMaterial);
            saved.add(bulkMaterial);
        }
        bulkPlanRepository.save(plan);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = bulkMaterialRepository.findAllById(materialIds);

        for (BulkMaterial material : materials) {
            AssertionUtils.must(material.getStatus() == BulkMaterialStatus.DRAFT, BulkMaterial.INVALID_STATUS.message("只有草稿状态的物料才可以删除"));
            bulkMaterialRepository.delete(material);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkMaterial submitMaterial(Long materialId) {
        var material = bulkMaterialRepository.require(materialId);
        material.submit();

        var orders = material.getPlan().getOrders();
        materialPlanManager.planFor(material,orders);

        bulkMaterialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkMaterial revokeMaterial(Long materialId) {
        var material = bulkMaterialRepository.require(materialId);
        material.revoke();

        var orders = material.getPlan().getOrders();
        materialPlanManager.planFor(material,orders);

        bulkMaterialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBudgets(Long planId, List<BudgetSaveCommand> commands) {
        var plan = bulkPlanRepository.require(planId);

        for (BudgetSaveCommand command : commands) {
            var bulkOrder = plan.findOrder(command.getBulkOrderId()).orElseThrow(BulkPlan.NO_SUCH_ORDER::toException);
            var budgetDto = command.getBudget();
            var budget = BulkOrderBudget.builder()
                .managementFee(budgetDto.getManagementFee())
                .materialFee(budgetDto.getMaterialFee())
                .otherFee(budgetDto.getOtherFee())
                .processingFee(budgetDto.getProcessingFee())
                .shippingFee(budgetDto.getShippingFee())
                .unitPrice(bulkOrder.getUnitPrice())
                .build();
            bulkOrder.applyBudget(budget);
            bulkOrder.tidyState();
            bulkOrderRepository.save(bulkOrder);
        }
        plan.tidyState();
        bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitBudgets(Long planId) {
        var plan = bulkPlanRepository.require(planId);
        plan.submitBudgets();
        plan.tidyState();
        bulkPlanRepository.save(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitMaterialPlan(Long planId) {
        var plan = bulkPlanRepository.require(planId);

        var orders = plan.getOrders();
        for (BulkMaterial material : plan.getMaterials()) {
            materialPlanManager.planFor(material,orders);
        }

        plan.submitMaterialPlan();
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
