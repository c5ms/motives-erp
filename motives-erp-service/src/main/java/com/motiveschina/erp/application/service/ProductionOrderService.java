package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.model.dto.ProductionOrderItemDto;
import com.motiveschina.erp.application.model.query.ProductionOrderQuery;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanFilter;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import com.motiveschina.erp.domain.production.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.BusinessException;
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
public class ProductionOrderService {

    private final ProductionOrderRepository productionOrderRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final ProductionPlanManager productionPlanManager;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionContractGenerator productionContractGenerator;

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder save(ProductionOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(productionOrderRepository::require)
            .orElseGet(ProductionOrder::new);

        var factory = factoryRepository.require(dto.getFactoryId());
        order.setFactory(factory);

        var customer = customerRepository.require(dto.getCustomerId());
        order.setCustomer(customer);
        order.setStyleNo(dto.getStyleNo());

        if (dto.getCompanyProfileId() != null) {
            var companyProfile = companyProfileRepository.require(dto.getCompanyProfileId());
            order.setCompanyProfile(companyProfile);
        } else {
            order.setCompanyProfile(null);
        }

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_ORDER));
            order.setStatus(ProductionOrderStatus.DRAFT);
            order.setProductionMode(Optional.ofNullable(dto.getProductionMode()).orElse(ProductionMode.OUTSOURCING));
            order.setType(Optional.ofNullable(dto.getType()).orElse(ProductionOrderType.SALES_ORDER));
        }

        order.setDeliveryDate(dto.getDeliveryDate());
        order.setSigningPlace(dto.getSigningPlace());

        if (order.getCompanyProfile() != null && org.apache.commons.lang3.StringUtils.isBlank(order.getSigningPlace())) {
            var signingLocation = order.getCompanyProfile().getSigningLocation();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(signingLocation)) {
                order.setSigningPlace(signingLocation);
            }
        }

        if (dto.getClauseId() != null) {
            var clause = clauseRepository.require(dto.getClauseId());
            order.setClause(clause);
        } else {
            order.setClause(null);
        }

        order.setClauseContent(dto.getClauseContent());
        order.setRemark(dto.getRemark());

        if (dto.getUnitPrice() != null) {
            order.getFee().setUnitPrice(dto.getUnitPrice());
        }

        order.recalculateTotalAmount();
        return productionOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<ProductionOrder> query(ProductionOrderQuery query, Pageable pageable) {
        var filter = ProductionOrderFilter.builder()
            .factoryId(query.getFactoryId())
            .status(query.getStatus())
            .type(query.getType())
            .productionMode(query.getProductionMode())
            .build();
        return productionOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder submit(Long id) {
        var order = productionOrderRepository.require(id);
        order.submit();
        productionOrderRepository.save(order);
        productionPlanManager.schedule(order);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder revoke(Long id) {
        var order = productionOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.SUBMITTED, ProductionOrder.INVALID_STATUS);
        productionPlanManager.unschedule(order);
        order.revoke();
        productionOrderRepository.save(order);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = productionOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        productionOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ProductionOrderItem> addItemsFromPlans(Long orderId, List<Long> planIds) {
        var order = productionOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        var saved = new ArrayList<ProductionOrderItem>();
        for (Long planId : planIds) {
            var plan = productionPlanRepository.require(planId);
            var existingItem = order.getItems().stream()
                .filter(item -> item.getProductionPlanId().equals(planId))
                .findFirst();
            if (existingItem.isPresent()) {
                continue;
            }
            var item = new ProductionOrderItem();
            item.setProductionOrder(order);
            item.setProductionPlanId(plan.getId());
            item.setSalesOrderId(plan.getSalesOrderId());
            item.setCustomer(plan.getCustomer());
            item.setStyleNo(plan.getStyleNo());

            for (var requirement : plan.getItems()) {
                var schedulePending = requirement.getProgress().getSchedulePending();
                if (schedulePending == null || schedulePending <= 0) {
                    continue;
                }
                var detail = new ProductionOrderDetail();
                detail.setProductionOrderItem(item);
                detail.setProductionRequirementId(requirement.getId());
                detail.setSalesOrderId(plan.getSalesOrderId());
                detail.setSalesOrderItemId(requirement.getSalesOrderItemId());
                detail.setCustomer(plan.getCustomer());
                detail.setStyleNo(plan.getStyleNo());
                detail.setQuantity(java.math.BigDecimal.valueOf(schedulePending));
                item.getDetails().add(detail);
            }

            order.getItems().add(item);
            saved.add(item);
        }
        order.recalculateTotalAmount();
        productionOrderRepository.save(order);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ProductionOrderItem> listItems(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        return order.getItems();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(List<Long> itemIds) {
        var orders = productionOrderRepository.findAll();
        for (var order : orders) {
            var itemsToRemove = order.getItems().stream()
                .filter(item -> itemIds.contains(item.getId()))
                .toList();
            if (!itemsToRemove.isEmpty()) {
                order.getItems().removeAll(itemsToRemove);
                order.recalculateTotalAmount();
                productionOrderRepository.save(order);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrderItem saveItem(ProductionOrderItemDto itemDto) {
        var order = productionOrderRepository.require(itemDto.getProductionOrderId());
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        var item = order.getItems().stream()
            .filter(i -> Objects.equals(itemDto.getId(), i.getId()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("加工项不存在"));

        if (itemDto.getDetails() != null) {
            for (var detailDto : itemDto.getDetails()) {
                var detail = item.getDetails().stream()
                    .filter(i -> Objects.equals(detailDto.getId(), i.getId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("加工明细不存在"));
                if (detailDto.getQuantity() != null) {
                    detail.setQuantity(detailDto.getQuantity());
                }
            }
        }

        order.recalculateTotalAmount();
        productionOrderRepository.save(order);
        return item;
    }

    @Transactional(readOnly = true)
    public List<ProductionPlan> listAvailableProductionPlans(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        var existingPlanIds = order.getItems().stream()
            .map(ProductionOrderItem::getProductionPlanId)
            .toList();

        var filter = ProductionPlanFilter.builder()
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .scheduleStatus(ProductionScheduleStatus.PENDING)
            .build();

        return productionPlanRepository.query(filter).stream()
            .filter(plan -> !existingPlanIds.contains(plan.getId()))
            .filter(plan -> order.getStyleNo() == null || order.getStyleNo().equals(plan.getStyleNo()))
            .toList();
    }

    /**
     * 生成加工合同文件
     *
     * @param orderId 加工单ID
     * @return 生成的系统文件
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionContract generateContract(Long orderId) throws Exception {
        var order = productionOrderRepository.require(orderId);
        if (order.getCustomer() == null) {
            throw BusinessException.of("加工单未设置客户");
        }
        if (order.getFactory() == null) {
            throw BusinessException.of("加工单未设置加工厂");
        }

        var contract = Optional.ofNullable(order.getContract()).orElseGet(() -> {
            var c = new ProductionContract();
            c.setProductionOrder(order);
            order.setContract(c);
            return c;
        });

        if (contract.getNo() == null) {
            contract.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_CONTRACT));
        }

        var sysFile = productionContractGenerator.generateContract(order);

        contract.setContractFile(sysFile);
        productionOrderRepository.save(order);

        return contract;
    }
}
