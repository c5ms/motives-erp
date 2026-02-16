package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.query.BulkBudgetQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetMaterial;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetMaterialRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItemRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetStatus;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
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
    private final BulkBudgetItemRepository bulkBudgetItemRepository;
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
        budget.setExchangeRate(dto.getExchangeRate());
        budget.setTaxRate(dto.getTaxRate());

        if (budget.isNew()) {
            budget.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_BUDGET));
            budget.setStatus(BulkBudgetStatus.DRAFT);
        }

        budget.tidy();
        return bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var budget = bulkBudgetRepository.require(id);
        AssertionUtils.must(budget.getStatus() == BulkBudgetStatus.DRAFT, "只有草稿状态可删除");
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
            budget.findItem(itemDto.getBulkOrderId()).ifPresent(item -> {
                item.setManagementFee(itemDto.getManagementFee());
                item.setOtherFee(itemDto.getOtherFee());
                item.setProcessingFee(itemDto.getProcessingFee());
                item.setShippingFee(itemDto.getShippingFee());
                item.setCommission(itemDto.getCommission());
                item.setTax(itemDto.getTax());
                item.setUnitPrice(item.getBulkOrder().getUnitPrice());
                item.tidy();
            });
        }

        budget.tidy();
        bulkBudgetRepository.save(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudget addOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        AssertionUtils.must(budget.getStatus() == BulkBudgetStatus.DRAFT || budget.getStatus() == BulkBudgetStatus.REVOKED, "只有草稿或撤销状态可删除");
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        var existingOrderIds = bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(item -> item.getBulkOrder().getId())
            .toList();
        for (BulkOrder order : addedOrders) {
            if (!existingOrderIds.contains(order.getId())) {
                order.setBudgetId(budgetId);
                order.setBudgetStatus(CompleteStatus.ONGOING);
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
                order.setBudgetId(null);
                order.setBudgetStatus(CompleteStatus.PENDING);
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
            .filter(bulkOrder -> Objects.isNull(bulkOrder.getBudgetId()))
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
        var spec = Specifications.query(BulkBudget.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(BulkBudget.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.like(root.get(BulkBudget.Fields.styleNo), "%" + query.getStyleNo() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(BulkBudget.Fields.status), query.getStatus()))
            .getSpec();
        return bulkBudgetRepository.findAll(spec, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkBudgetMaterial> saveMaterials(Long budgetId, List<BulkBudgetMaterialDto> materialDtos) {
        var budget = bulkBudgetRepository.require(budgetId);

        var saved = new ArrayList<BulkBudgetMaterial>();
        for (BulkBudgetMaterialDto dto : materialDtos) {
            var bulkBudgetMaterial = Optional.ofNullable(dto.getId())
                .flatMap(budget::findMaterial)
                .orElseGet(budget::createNewMaterial);

            bulkBudgetMaterial.setMaterial(null);
            if (dto.getMaterialId() != null) {
                var material = materialRepository.require(dto.getMaterialId());
                bulkBudgetMaterial.setMaterial(material);
            }

            bulkBudgetMaterial.setCategory(dto.getCategory());
            bulkBudgetMaterial.setPart(dto.getPart());
            bulkBudgetMaterial.setName(dto.getName());
            bulkBudgetMaterial.setRemark(dto.getRemark());
            bulkBudgetMaterial.setConsumption(dto.getConsumption());
            bulkBudgetMaterial.setMaterialCode(dto.getMaterialCode());
            bulkBudgetMaterial.setMaterialName(dto.getMaterialName());
            bulkBudgetMaterial.setMaterialColor(dto.getMaterialColor());
            bulkBudgetMaterial.setMaterialSpecification(dto.getMaterialSpecification());
            bulkBudgetMaterial.setUseUnit(dto.getUseUnit());
            bulkBudgetMaterial.setConversionRate(dto.getConversionRate());
            bulkBudgetMaterial.setPurchasePrice(dto.getPurchasePrice());
            bulkBudgetMaterial.setPurchaseCurrency(dto.getPurchaseCurrency());
            bulkBudgetMaterial.setTaxRate(budget.getTaxRate());
            bulkBudgetMaterial.setExchangeRate(budget.getExchangeRate());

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
        if (materialIds == null || materialIds.isEmpty()) {
            return;
        }

        var materials = bulkBudgetMaterialRepository.findAllById(materialIds);
        var budgetIds = materials.stream()
            .map(m -> m.getBudget().getId())
            .distinct()
            .toList();

        bulkBudgetMaterialRepository.deleteAll(materials);
        bulkBudgetMaterialRepository.flush();

        var budgets = bulkBudgetRepository.findAllById(budgetIds);
        for (BulkBudget budget : budgets) {
            budget.tidy();
        }
        bulkBudgetRepository.saveAll(budgets);
    }


    @Transactional(rollbackFor = Exception.class)
    public List<BulkBudgetMaterial> importFromBom(Long budgetId) {
        return new ArrayList<>();
    }

}

