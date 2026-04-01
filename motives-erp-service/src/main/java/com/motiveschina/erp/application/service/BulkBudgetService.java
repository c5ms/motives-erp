package com.motiveschina.erp.application.service;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.converter.BulkBudgetConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetItemDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.query.BulkBudgetQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.budget.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateLookup;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkBudgetService {

    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final MaterialRepository materialRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkBudgetMaterialRepository bulkBudgetMaterialRepository;
    private final BulkBudgetItemRepository bulkBudgetItemRepository;

    private final BulkBudgetConverter bulkBudgetConverter;
    private final BulkOrderConverter bulkOrderConverter;
    private final ExchangeRateLookup exchangeRateLookup;

    @Transactional(rollbackFor = Exception.class)
    public BulkBudgetDto save(BulkBudgetDto dto) {
        var budget = Optional.ofNullable(dto.getId())
            .map(bulkBudgetRepository::require)
            .orElseGet(BulkBudget::new);

        var customer = customerRepository.require(dto.getCustomerId());
        budget.setCustomer(customer);
        budget.setStyle(styleRepository.require(dto.getStyleId()));
        budget.setRemark(dto.getRemark());
        if (budget.isNew() && dto.getExchangeRate() == null) {
            budget.setExchangeRate(exchangeRateLookup.resolveRateForCurrency(YearMonth.now(), SystemConstants.CURRENCY_CNY));
        } else {
            budget.setExchangeRate(dto.getExchangeRate());
        }
        budget.setTaxRate(dto.getTaxRate());

        if (budget.isNew()) {
            budget.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_BUDGET));
            budget.setStatus(BulkBudgetStatus.DRAFT);
        }

        budget.tidy();
        return bulkBudgetConverter.toDto(bulkBudgetRepository.save(budget));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var budget = bulkBudgetRepository.require(id);
        AssertionUtils.must(budget.getStatus() == BulkBudgetStatus.DRAFT, "只有草稿状态可删除");
        bulkBudgetRepository.delete(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudgetDto submit(Long id) {
        var budget = bulkBudgetRepository.require(id);
        budget.submit();
        bulkBudgetRepository.save(budget);

        for (BulkBudgetItem item : budget.getItems()) {
            var order = item.getBulkOrder();
            order.setBudgetStatus(CompleteStatus.COMPLETED);
            order.tidy();
            bulkOrderRepository.saveAndFlush(order);
        }

        return bulkBudgetConverter.toDto(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudgetDto revoke(Long id) {
        var budget = bulkBudgetRepository.require(id);
        budget.revoke();
        bulkBudgetRepository.save(budget);

        for (BulkBudgetItem item : budget.getItems()) {
            var order = item.getBulkOrder();
            order.setBudgetStatus(CompleteStatus.ONGOING);
            order.tidy();
            bulkOrderRepository.save(order);
        }

        return bulkBudgetConverter.toDto(budget);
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
    public BulkBudgetDto addOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        var existingOrderIds = bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(item -> item.getBulkOrder().getId())
            .toList();
        for (BulkOrder order : addedOrders) {
            if (!existingOrderIds.contains(order.getId())) {
                var item = budget.createNewItem(order);
                item.setUnitPrice(order.getUnitPrice());
                bulkBudgetItemRepository.save(item);
                order.setBudget(budget);
                order.setBudgetItem(item);
                order.setBudgetStatus(CompleteStatus.ONGOING);
                bulkOrderRepository.save(order);
            }
        }
        bulkBudgetRepository.save(budget);
        return bulkBudgetConverter.toDto(budget);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkBudgetDto removeOrders(Long budgetId, List<Long> orderIds) {
        var budget = bulkBudgetRepository.require(budgetId);
        var items = bulkBudgetItemRepository.findByBudgetId(budgetId);
        for (BulkBudgetItem item : items) {
            if (orderIds.contains(item.getBulkOrder().getId())) {
                var order = item.getBulkOrder();
                order.setBudget(null);
                order.setBudgetItem(null);
                order.setBudgetStatus(CompleteStatus.PENDING);
                bulkOrderRepository.save(order);
                bulkBudgetItemRepository.delete(item);
            }
        }
        return bulkBudgetConverter.toDto(bulkBudgetRepository.save(budget));
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listAvailableOrders(Long budgetId) {
        var budget = bulkBudgetRepository.require(budgetId);
        return bulkOrderRepository.findAvailableOrdersForBudget(budget.getCustomer().getId(), budget.getStyle().getId(), Lists.newArrayList(BulkOrderStatus.EFFECTIVE))
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listBoundOrders(Long budgetId) {
        return bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(BulkBudgetItem::getBulkOrder)
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkBudgetItemDto> listBudgetItems(Long budgetId) {
        return bulkBudgetItemRepository.findByBudgetId(budgetId).stream()
            .map(bulkBudgetConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<BulkBudgetDto> query(BulkBudgetQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkBudget.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(BulkBudget.Fields.no), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(BulkBudget.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(BulkBudget.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(BulkBudget.Fields.status), query.getStatus()))
            .getSpec();
        return bulkBudgetRepository.findAll(spec, pageable).map(bulkBudgetConverter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkBudgetMaterialDto> saveMaterials(Long budgetId, List<BulkBudgetMaterialDto> materialDtos) {
        var budget = bulkBudgetRepository.require(budgetId);

        var saved = new ArrayList<BulkBudgetMaterial>();
        for (BulkBudgetMaterialDto dto : materialDtos) {
            var bulkBudgetMaterial = Optional.ofNullable(dto.getId())
                .flatMap(budget::findMaterial)
                .orElseGet(budget::createNewMaterial);

//            Optional.ofNullable(dto.getMaterialId())
//                .map(materialRepository::require)
//                .ifPresent(material -> {
//                    bulkBudgetMaterial.setMaterial(material);
//                    bulkBudgetMaterial.setCategory(material.getCategory());
//                });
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

        budget.tidy();
        bulkBudgetRepository.save(budget);
        return saved.stream().map(bulkBudgetConverter::toBulkBudgetMaterialDto).toList();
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
    public List<BulkBudgetMaterialDto> importFromBom(Long budgetId) {
        return new ArrayList<>();
    }

    @Transactional(readOnly = true)
    public Optional<BulkBudgetDto> getById(Long id) {
        return bulkBudgetRepository.findById(id).map(bulkBudgetConverter::toDto);
    }

}

