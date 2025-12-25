package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseOtherFeeDto;
import com.motiveschina.erp.application.model.query.PurchaseContractQuery;
import com.motiveschina.erp.application.service.support.FileManager;
import com.motiveschina.erp.application.service.support.MaterialPlanManagerV2;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.domain.plan.materialv2.MaterialSchedule;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleItem;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleRepository;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import com.motiveschina.erp.domain.purchasev2.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseContractService {

    private final PurchaseContractRepository purchaseContractRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final PurchaseContractGenerator purchaseContractGenerator;
    private final FileManager fileManager;
    private final MaterialPlanManagerV2 materialPlanManagerV2;
    private final PurchaseOtherFeeRepository purchaseOtherFeeRepository;
    private final PurchaseContractSummaryRepository purchaseContractSummaryRepository;
    private final MaterialRepository materialRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<PurchaseContract> query(PurchaseContractQuery query, Pageable pageable) {
        var filter = PurchaseContractFilter.builder()
            .status(query.getStatus())
            .build();
        return purchaseContractRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract save(PurchaseContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(purchaseContractRepository::require)
            .orElseGet(PurchaseContract::new);

        if (contract.isNew()) {
            var supplier = supplierRepository.require(dto.getSupplierId());
            contract.setSupplier(supplier);
            if (dto.getCustomerId() != null) {
                var customer = customerRepository.require(dto.getCustomerId());
                contract.setCustomer(customer);
            }
            contract.setNo(ServiceUtils.nextNo(NoType.PURCHASE_CONTRACT));
        } else {
            if (dto.getCustomerId() != null) {
                var customer = customerRepository.require(dto.getCustomerId());
                contract.setCustomer(customer);
            }
        }

        if (dto.getCompanyProfileId() != null) {
            var companyProfile = companyProfileRepository.require(dto.getCompanyProfileId());
            contract.setCompanyProfile(companyProfile);
        }

        if (dto.getClauseId() != null) {
            var clause = clauseRepository.require(dto.getClauseId());
            contract.setClause(clause);
            contract.setClauseContent(clause.getContent());
        }

        if (dto.getClauseContent() != null) {
            contract.setClauseContent(dto.getClauseContent());
        }

        contract.setSigningPlace(dto.getSigningPlace());
        contract.setCustomContractNo(dto.getCustomContractNo());
        contract.setPaymentMethod(dto.getPaymentMethod());

        if (dto.getTaxRate() != null) {
            contract.setTaxRate(dto.getTaxRate());
        } else if (contract.isNew()) {
            contract.setTaxRate(java.math.BigDecimal.ZERO);
        }

        if (dto.getCurrency() != null && !dto.getCurrency().isBlank()) {
            contract.setCurrency(dto.getCurrency());
        } else if (contract.isNew()) {
            contract.setCurrency("CNY");
        }

        if (dto.getMaterialCategory() != null) {
            contract.setMaterialCategory(dto.getMaterialCategory());
        }

        if (dto.getPurchaseType() != null) {
            contract.setPurchaseType(dto.getPurchaseType());
        } else if (contract.isNew()) {
            throw new IllegalArgumentException("采购方式必填");
        }

        if (dto.getPurpose() != null) {
            contract.setPurpose(dto.getPurpose());
        } else if (contract.isNew()) {
            throw new IllegalArgumentException("采购目的必填");
        }

        if (dto.getContractTerm() != null && !dto.getContractTerm().isBlank()) {
            contract.setContractTerm(dto.getContractTerm());
        } else if (contract.isNew()) {
            throw new IllegalArgumentException("合同账期必填");
        }

        if (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()) {
            contract.setIncoterms(dto.getIncoterms());
        } else if (contract.isNew()) {
            throw new IllegalArgumentException("价格条款必填");
        }

        if (dto.getLightSource() != null && !dto.getLightSource().isBlank()) {
            contract.setLightSource(dto.getLightSource());
        }

        contract.tidy();
        var savedContract = purchaseContractRepository.save(contract);
        generateSummaries(savedContract);
        return purchaseContractRepository.save(savedContract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = purchaseContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), PurchaseContract.INVALID_STATUS.message("只有草稿或撤销状态的合同可以删除"));
        purchaseContractRepository.delete(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract submit(Long id) throws Exception {
        var contract = purchaseContractRepository.require(id);
        contract.submit();
        generateContractFileIfPossible(contract);
        purchaseContractRepository.save(contract);
        materialPlanManagerV2.contract(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract revoke(Long id) {
        var contract = purchaseContractRepository.require(id);
        contract.revoke();
        purchaseContractRepository.save(contract);
        materialPlanManagerV2.revokeContract(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract regenerateContract(Long id) throws Exception {
        var contract = purchaseContractRepository.require(id);
        generateContractFileIfPossible(contract);
        return purchaseContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<MaterialSchedule> queryAvailableSchedules(Long contractId) {
        var contract = purchaseContractRepository.require(contractId);

        var filteredSchedules = materialScheduleRepository.findBySupplierIdAndContracted(contract.getSupplier().getId(), false);

        // todo: schedule中需要有客户对象
        if (contract.getCustomer() != null) {
            filteredSchedules = filteredSchedules.stream()
                .filter(schedule -> schedule.getPlan() != null
                    && schedule.getPlan().getCustomer() != null
                    && Objects.equals(schedule.getPlan().getCustomer().getId(), contract.getCustomer().getId()))
                .collect(Collectors.toList());
        }

        if (contract.getMaterialCategory() != null) {
            filteredSchedules = filteredSchedules.stream()
                .filter(schedule -> contract.getMaterialCategory().equals(schedule.getMaterialCategory()))
                .collect(Collectors.toList());
        }

        if (contract.getItems() == null || contract.getItems().isEmpty()) {
            return filteredSchedules;
        }

        var existingScheduleIds = contract.getItems().stream()
            .map(PurchaseContractItem::getScheduleId)
            .filter(java.util.Objects::nonNull)
            .collect(java.util.stream.Collectors.toSet());

        return filteredSchedules.stream()
            .filter(schedule -> !existingScheduleIds.contains(schedule.getId()))
            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = purchaseContractRepository.require(contractId);
        var schedules = scheduleIds.stream()
            .map(materialScheduleRepository::require)
            .collect(Collectors.toList());

        var salesOrderIds = schedules.stream()
            .map(MaterialSchedule::getSalesOrderId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, LocalDate> deliveryDateMap = getDeliveryDateMap(salesOrderIds);

        contract.addItemsFromSchedules(schedules);
        var savedContract = purchaseContractRepository.save(contract);

        for (var item : savedContract.getItems()) {
            if (item.getSalesOrderId() != null) {
                var deliveryDate = deliveryDateMap.get(item.getSalesOrderId());
                if (deliveryDate != null) {
                    item.setDeliveryDate(deliveryDate);
                }
            }
        }

        generateSummaries(savedContract);
        return purchaseContractRepository.save(savedContract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract removeItem(Long contractId, Long itemId) {
        var contract = purchaseContractRepository.require(contractId);
        contract.removeItem(itemId);
        var savedContract = purchaseContractRepository.save(contract);
        generateSummaries(savedContract);
        return purchaseContractRepository.save(savedContract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOtherFee saveOtherFee(Long contractId, PurchaseOtherFeeDto dto) {
        var contract = purchaseContractRepository.require(contractId);
        var fee = Optional.ofNullable(dto.getId())
            .flatMap(purchaseOtherFeeRepository::findById)
            .orElseGet(() -> {
                var newFee = new PurchaseOtherFee();
                newFee.setPurchaseContract(contract);
                contract.getOtherFees().add(newFee);
                return newFee;
            });

        if (fee.getId() == null) {
            fee.setSalesOrderId(dto.getSalesOrderId());
        }
        fee.setFeeType(dto.getFeeType());
        fee.setOtherFee(dto.getOtherFee());
        fee.setOtherFeeDesc(dto.getOtherFeeDesc());

        var savedFee = purchaseOtherFeeRepository.save(fee);
        contract.tidy();
        purchaseContractRepository.save(contract);
        return savedFee;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOtherFee(Long feeId) {
        var fee = purchaseOtherFeeRepository.require(feeId);
        var contractId = fee.getPurchaseContract() != null ? fee.getPurchaseContract().getId() : null;
        var contract = fee.getPurchaseContract();

        if (contract != null && contract.getOtherFees() != null) {
            contract.getOtherFees().remove(fee);
        }

        purchaseOtherFeeRepository.delete(fee);
        recalculateContractFee(contractId);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOtherFee> listOtherFees(Long contractId) {
        return purchaseOtherFeeRepository.findByContractId(contractId);
    }


    @Transactional(readOnly = true)
    public List<SalesOrder> listRelatedSalesOrders(Long contractId) {
        var contract = purchaseContractRepository.require(contractId);
        var salesOrderIds = contract.getItems().stream()
            .map(PurchaseContractItem::getSalesOrderId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (salesOrderIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return salesOrderRepository.findAllById(salesOrderIds);
    }

    private void recalculateContractFee(Long contractId) {
        if (contractId == null) {
            return;
        }
        var contract = purchaseContractRepository.require(contractId);
        var otherFees = purchaseOtherFeeRepository.findByContractId(contractId);
        contract.getOtherFees().clear();
        contract.getOtherFees().addAll(otherFees);
        contract.tidy();
        purchaseContractRepository.save(contract);
    }

    private void generateSummaries(PurchaseContract contract) {
        if (contract.getId() == null) {
            return;
        }
        purchaseContractSummaryRepository.deleteByContractId(contract.getId());
        contract.getSummaries().clear();

        var scheduleIds = contract.getItems().stream()
            .map(PurchaseContractItem::getScheduleId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(scheduleIds)) {
            return;
        }

        var schedules = materialScheduleRepository.findAllById(scheduleIds).stream()
            .filter(schedule -> CollectionUtils.isNotEmpty(schedule.getItems()))
            .toList();

        if (CollectionUtils.isEmpty(schedules)) {
            return;
        }

        var salesOrderIds = schedules.stream()
            .flatMap(schedule -> schedule.getItems().stream())
            .map(MaterialScheduleItem::getSalesOrderId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, LocalDate> deliveryDateMap = getDeliveryDateMap(salesOrderIds);

        Map<String, PurchaseContractSummary> groupedMap = new LinkedHashMap<>();

        schedules.stream()
            .flatMap(schedule -> schedule.getItems().stream()
                .filter(item -> item.getSupplierMaterial() != null
                    && item.getSupplierMaterial().getId() != null
                    && item.getUnitPrice() != null)
                .map(item -> new ScheduleItemContext(schedule, item)))
            .forEach(context -> processItem(context, groupedMap, contract, deliveryDateMap));

        if (!groupedMap.isEmpty()) {
            contract.getSummaries().addAll(purchaseContractSummaryRepository.saveAll(groupedMap.values()));
        }
    }

    private Map<Long, LocalDate> getDeliveryDateMap(Set<Long> salesOrderIds) {
        Map<Long, LocalDate> deliveryDateMap = new HashMap<>();
        if (!salesOrderIds.isEmpty()) {
            var productionSchedules = productionScheduleRepository.findBySalesOrderIdIn(salesOrderIds);
            productionSchedules.stream()
                .filter(ps -> ps.getDeliveryDate() != null)
                .collect(Collectors.groupingBy(ProductionSchedule::getSalesOrderId))
                .forEach((salesOrderId, psList) ->
                    psList.stream()
                        .findFirst()
                        .ifPresent(ps -> deliveryDateMap.put(salesOrderId, ps.getDeliveryDate())));
        }
        return deliveryDateMap;
    }

    private void processItem(ScheduleItemContext context, Map<String, PurchaseContractSummary> groupedMap, PurchaseContract contract, Map<Long, LocalDate> deliveryDateMap) {
        String key = getKey(context.item);
        groupedMap.compute(key, (k, existing) -> {
            if (existing != null) {
                return mergeItem(existing, context.item);
            } else {
                return createSummary(context, contract, deliveryDateMap);
            }
        });
    }

    private static String getKey(MaterialScheduleItem item) {
        return String.join("-", new String[]{
            String.valueOf(item.getSalesOrderId()),
            String.valueOf(item.getSupplierMaterial().getId()),
            item.getSupplierMaterialColor() != null ? item.getSupplierMaterialColor() : "",
            item.getSupplierMaterialSize() != null ? item.getSupplierMaterialSize() : "",
            String.valueOf(item.getUnitPrice())
        });
    }

    private PurchaseContractSummary mergeItem(PurchaseContractSummary existing, MaterialScheduleItem item) {
        BigDecimal existingQty = Optional.ofNullable(existing.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal newQty = Optional.ofNullable(item.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal totalQty = existingQty.add(newQty);

        BigDecimal existingPrice = Optional.ofNullable(existing.getPrice()).orElse(BigDecimal.ZERO);
        BigDecimal newPrice = Optional.ofNullable(item.getUnitPrice()).orElse(BigDecimal.ZERO);
        BigDecimal existingAmount = existingQty.multiply(existingPrice);
        BigDecimal newAmount = newQty.multiply(newPrice);
        BigDecimal totalAmount = existingAmount.add(newAmount);
        BigDecimal weightedAveragePrice = totalQty.compareTo(BigDecimal.ZERO) > 0
            ? totalAmount.divide(totalQty, java.math.RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        existing.setPrice(weightedAveragePrice);
        existing.setQuantity(totalQty);
        existing.calculateFee(existing.getPurchaseContract().getTaxRate());
        return existing;
    }

    private PurchaseContractSummary createSummary(ScheduleItemContext context, PurchaseContract contract, Map<Long, LocalDate> deliveryDateMap) {
        var item = context.item;
        var supplierMaterial = item.getSupplierMaterial();

        var summary = new PurchaseContractSummary();
        summary.setPurchaseContract(contract);
        if (supplierMaterial != null) {
            summary.setSupplierMaterial(supplierMaterial);
            if (supplierMaterial.getMaterialId() != null) {
                materialRepository.findById(supplierMaterial.getMaterialId()).ifPresent(summary::setMaterial);
            }
        }
        summary.setSalesOrderId(item.getSalesOrderId());
        var deliveryDate = item.getSalesOrderId() != null
            ? deliveryDateMap.getOrDefault(item.getSalesOrderId(), context.schedule.getDeliveryDate())
            : context.schedule.getDeliveryDate();
        summary.setDeliveryDate(deliveryDate);
        summary.setSupplierMaterialColor(item.getSupplierMaterialColor());
        summary.setSupplierMaterialSize(item.getSupplierMaterialSize());
        summary.setPrice(item.getUnitPrice());
        summary.setQuantity(Optional.ofNullable(item.getQuantity()).orElse(BigDecimal.ZERO));
        summary.calculateFee(contract.getTaxRate());
        return summary;
    }

    private record ScheduleItemContext(MaterialSchedule schedule, MaterialScheduleItem item) {
    }

    private void generateContractFileIfPossible(PurchaseContract contract) throws Exception {
        if (contract.canGenerate()) {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = purchaseContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }
}

