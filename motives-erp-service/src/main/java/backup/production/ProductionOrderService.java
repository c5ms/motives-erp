package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.model.dto.ProductionOrderItemDto;
import com.motiveschina.erp.application.model.query.ProductionOrderQuery;
import com.motiveschina.erp.application.service.support.FileManager;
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
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final FileManager fileManager;

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder save(ProductionOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(productionOrderRepository::require)
            .orElseGet(ProductionOrder::new);

        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS.message("加工单已生效，不允许修改"));

        var factory = factoryRepository.require(dto.getFactoryId());
        order.setFactory(factory);

        var customer = customerRepository.require(dto.getCustomerId());
        order.setCustomer(customer);
        order.setStyleNo(dto.getStyleNo());

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_ORDER));
            order.setStatus(ProductionOrderStatus.DRAFT);
            order.setProductionMode(ProductionMode.OUTSOURCING);
            order.setType(ProductionOrderType.SALES_ORDER);
            order.getContract().setProductionOrder( order);
        }

        order.setDeliveryDate(dto.getDeliveryDate());
        order.setRemark(dto.getRemark());
        if (order.getContract() == null) {
            order.setContract(new ProductionContract());
        }

        order.recalculateTotalAmount();
        var savedOrder = productionOrderRepository.save(order);
        regenerateContractIfNeeded(savedOrder);
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Page<ProductionOrder> query(ProductionOrderQuery query, Pageable pageable) {
        var filter = ProductionOrderFilter.builder()
            .factoryId(query.getFactoryId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .status(query.getStatus())
            .contractStatus(query.getContractStatus())
            .contractNo(query.getContractNo())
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
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.EFFECTIVE, ProductionOrder.INVALID_STATUS);
        if (order.getContract() != null && order.getContract().getStatus() == ProductionContractStatus.EFFECTIVE) {
            throw new IllegalStateException("已提交合同的加工单不能撤销");
        }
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
        productionPlanManager.unschedule(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ProductionOrderItem> addItemsFromPlans(Long orderId, List<Long> planIds) {
        var order = productionOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS.message("加工单已生效，不允许添加加工项"));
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
                detail.setQuantity(schedulePending);
                item.getDetails().add(detail);
            }

            order.getItems().add(item);
            saved.add(item);
        }
        order.recalculateTotalAmount();
        var savedOrder = productionOrderRepository.save(order);
        regenerateContractIfNeeded(savedOrder);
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
            AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS.message("加工单已生效，不允许删除加工项"));
            var itemsToRemove = order.getItems().stream()
                .filter(item -> itemIds.contains(item.getId()))
                .toList();
            if (!itemsToRemove.isEmpty()) {
                order.getItems().removeAll(itemsToRemove);
                order.recalculateTotalAmount();
                var savedOrder = productionOrderRepository.save(order);
                regenerateContractIfNeeded(savedOrder);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrderItem saveItem(ProductionOrderItemDto itemDto) {
        var order = productionOrderRepository.require(itemDto.getProductionOrderId());
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS.message("加工单已生效，不允许修改加工项"));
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
                detail.setQuantity(Optional.ofNullable(detailDto.getQuantity()).map(BigDecimal::intValue).orElse(0));
            }
        }

        order.recalculateTotalAmount();
        var savedOrder = productionOrderRepository.save(order);
        regenerateContractIfNeeded(savedOrder);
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

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract saveContract(Long orderId, com.motiveschina.erp.application.model.dto.ProductionContractDto contractDto) {
        var order = productionOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getContract()).orElseGet(() -> {
            var c = new ProductionContract();
            c.setProductionOrder(order);
            order.setContract(c);
            return c;
        });

        AssertionUtils.must(contract.getStatus() == ProductionContractStatus.DRAFT || contract.getStatus() == ProductionContractStatus.PENDING, ProductionContract.INVALID_STATUS.message("加工合同已提交，不允许修改"));

        if (contract.getStatus() == ProductionContractStatus.PENDING) {
            contract.setStatus(ProductionContractStatus.DRAFT);
        }

        if (contractDto.getCompanyProfileId() != null) {
            var companyProfile = companyProfileRepository.require(contractDto.getCompanyProfileId());
            contract.setCompanyProfile(companyProfile);
        } else {
            contract.setCompanyProfile(null);
        }

        if (contractDto.getSigningPlace() != null) {
            contract.setSigningPlace(contractDto.getSigningPlace());
        } else if (contract.getCompanyProfile() != null && org.apache.commons.lang3.StringUtils.isBlank(contract.getSigningPlace())) {
            var signingLocation = contract.getCompanyProfile().getSigningLocation();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(signingLocation)) {
                contract.setSigningPlace(signingLocation);
            }
        }

        if (contractDto.getClauseId() != null) {
            var clause = clauseRepository.require(contractDto.getClauseId());
            contract.setClause(clause);
        } else {
            contract.setClause(null);
        }

        if (contractDto.getClauseContent() != null) {
            contract.setClauseContent(contractDto.getClauseContent());
        }

        if (contractDto.getUnitPrice() != null) {
            contract.setUnitPrice(contractDto.getUnitPrice());
        }

        order.recalculateTotalAmount();
        productionOrderRepository.save(order);

        try {
            if (contract.canGenerate()) {
                if (contract.getNo() == null) {
                    contract.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_CONTRACT));
                }
                var sysFile = productionContractGenerator.generateContract(contract);
                contract.setContractFile(sysFile);
                productionOrderRepository.save(order);
            }
        } catch (Exception e) {
            throw new RuntimeException("生成合同文件失败: " + e.getMessage(), e);
        }

        return contract;
    }

    /**
     * 撤销加工合同
     *
     * @param orderId 加工单ID
     * @return 撤销后的加工合同
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionContract revokeContract(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getContract())
            .orElseThrow(() -> new IllegalArgumentException("加工合同不存在"));
        contract.revoke();
        productionOrderRepository.save(order);
        return contract;
    }

    /**
     * 提交加工合同
     *
     * @param orderId 加工单ID
     * @return 提交后的加工合同
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionContract submitContract(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getContract())
            .orElseThrow(() -> new IllegalArgumentException("加工合同不存在"));
        contract.submit();
        productionOrderRepository.save(order);
        return contract;
    }

    /**
     * 重新生成加工合同文件
     *
     * @param orderId 加工单ID
     * @return 重新生成后的加工合同
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionContract regenerateContract(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        var contract = Optional.ofNullable(order.getContract())
            .orElseThrow(() -> new IllegalArgumentException("加工合同不存在"));
        AssertionUtils.must(contract.getStatus() != ProductionContractStatus.EFFECTIVE, ProductionContract.INVALID_STATUS.message("已生效的合同不允许重新生成"));
        if (!contract.canGenerate()) {
            throw new IllegalStateException("合同信息不完整，无法生成合同文件");
        }
        if (contract.getNo() == null) {
            contract.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_CONTRACT));
        }
        try {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
            productionOrderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("生成合同文件失败: " + e.getMessage(), e);
        }
        return contract;
    }

    /**
     * 如果合同已经生成过，则重新生成合同文件
     *
     * @param order 加工单
     */
    private void regenerateContractIfNeeded(ProductionOrder order) {
        var contract = order.getContract();
        if (contract == null) {
            return;
        }
        if (contract.getNo() == null || contract.getContractFile() == null) {
            return;
        }
        if (!contract.canGenerate()) {
            return;
        }
        try {
            fileManager.removeFile(contract.getContractFile());
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
            productionOrderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("重新生成合同文件失败: " + e.getMessage(), e);
        }
    }

}
