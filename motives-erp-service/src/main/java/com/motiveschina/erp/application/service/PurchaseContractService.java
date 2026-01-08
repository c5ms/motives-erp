package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.query.PurchaseContractQuery;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.application.service.manager.ApprovalFormComponentManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleStatus;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseContractService {

    private final PurchaseContractRepository purchaseContractRepository;
    private final PurchaseContractItemRepository purchaseContractItemRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final PurchaseContractGenerator purchaseContractGenerator;
    private final FileManager fileManager;
    private final SettlementManager settlementManager;
    private final ApprovalFormComponentManager approvalFormComponentManager;
    private final DingClient dingClient;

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
            AssertionUtils.must(dto.getSupplierId() != null, "供应商ID不能为空");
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
        }
        AssertionUtils.must(!contract.isNew() || dto.getPurchaseType() != null, "采购方式必填");

        if (dto.getPurpose() != null) {
            contract.setPurpose(dto.getPurpose());
        }
        AssertionUtils.must(!contract.isNew() || dto.getPurpose() != null, "采购目的必填");

        if (dto.getContractTerm() != null && !dto.getContractTerm().isBlank()) {
            contract.setContractTerm(dto.getContractTerm());
        }
        AssertionUtils.must(!contract.isNew() || (dto.getContractTerm() != null && !dto.getContractTerm().isBlank()), "合同账期必填");

        if (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()) {
            contract.setIncoterms(dto.getIncoterms());
        }
        AssertionUtils.must(!contract.isNew() || (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()), "价格条款必填");

        if (dto.getLightSource() != null && !dto.getLightSource().isBlank()) {
            contract.setLightSource(dto.getLightSource());
        }

        contract.tidy();
        generateEntries(contract);
        purchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = purchaseContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), PurchaseContract.INVALID_STATUS.message("只有草稿或撤销状态的合同可以删除"));
        purchaseContractRepository.delete(contract);

        var schedules = materialScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(MaterialSchedule::releaseContract);
        materialScheduleRepository.saveAll(schedules);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract review(Long id)  {
        var contract = purchaseContractRepository.require(id);
        contract.review();
        approvalFormComponentManager.startPurchaseProcessInstance(contract);
        purchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract submit(Long id) throws Exception {
        var contract = purchaseContractRepository.require(id);
        contract.submit();
        generateContractFileIfPossible(contract);
        purchaseContractRepository.save(contract);

        adjustContractForSchedules(contract);

        settlementManager.generatePurchaseSettlement(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract revoke(Long id) {
        var contract = purchaseContractRepository.require(id);
        contract.revoke();
        purchaseContractRepository.save(contract);

        adjustContractForSchedules(contract);

        settlementManager.invalidatePurchaseSettlement(contract);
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
        var filteredSchedules = materialScheduleRepository.findBySupplierIdAndContractIdIsNull(contract.getSupplier().getId());
        return filteredSchedules.stream()
            .filter(contract::isMatch)
            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = purchaseContractRepository.require(contractId);
        var schedules = materialScheduleRepository.findAllById(scheduleIds)
            .stream()
            .filter(contract::isMatch)
            .toList();

        contract.addItemsFromSchedules(schedules);

        for (MaterialSchedule schedule : schedules) {
            applySchedule(schedule, contract);
        }

        contract.tidy();
        generateEntries(contract);
        purchaseContractRepository.save(contract);

        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract removeItem(Long contractId, Long itemId) {
        var contract = purchaseContractRepository.require(contractId);
        var removed = contract.removeItem(itemId);

        removed.ifPresent(item -> {
            var schedule = materialScheduleRepository.require(item.getScheduleId());
            schedule.releaseContract();
            materialScheduleRepository.save(schedule);
        });

        contract.tidy();
        generateEntries(contract);
        purchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContractItemFee saveItemFee(Long contractId, PurchaseContractItemFeeDto dto) {
        var contract = purchaseContractRepository.require(contractId);
        var item = contract.getItem(dto.getPurchaseContractItemId()).orElseThrow(PurchaseContract.INVALID_STATUS.message("合同项必须属于指定的合同")::toException);

        var fee = Optional.ofNullable(dto.getId())
            .flatMap(id -> item.getFees().stream().filter(f -> Objects.equals(f.getId(), id)).findFirst())
            .orElseGet(() -> {
                var newFee = new PurchaseContractItemFee();
                newFee.setPurchaseContractItem(item);
                newFee.setBulkOrderId(item.getBulkOrderId());
                item.getFees().add(newFee);
                return newFee;
            });

        fee.setFeeType(dto.getFeeType());
        fee.setAmount(dto.getAmount());
        fee.setRemark(dto.getRemark());

        contract.tidy();
        purchaseContractRepository.save(contract);
        return fee;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItemFee(Long contractId, Long itemId, Long feeId) {
        var contract = purchaseContractRepository.require(contractId);
        var item = purchaseContractItemRepository.require(itemId);
        AssertionUtils.must(Objects.equals(item.getPurchaseContract().getId(), contractId), PurchaseContract.INVALID_STATUS.message("合同项必须属于指定的合同"));

        if (item.getFees() != null) {
            item.getFees().removeIf(f -> Objects.equals(f.getId(), feeId));
        }

        contract.tidy();
        purchaseContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<PurchaseContractItemFee> listItemFees(Long contractId) {
        var contract = purchaseContractRepository.require(contractId);
        return contract.getItems().stream()
            .flatMap(item -> item.getFees() != null ? item.getFees().stream() : java.util.stream.Stream.empty())
            .collect(Collectors.toList());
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

    private void applySchedule(MaterialSchedule schedule, PurchaseContract contract) {
        schedule.signupContract(contract.getId());
        var scheduleStatus = switch (contract.getStatus()) {
            case DRAFT, REVOKED, REVIEW, REFUSE -> MaterialScheduleStatus.CONTRACT_DRAFT;
            case EFFECTIVE -> MaterialScheduleStatus.CONTRACT_EFFECTIVE;
        };
        schedule.setStatus(scheduleStatus);
        materialScheduleRepository.save(schedule);
    }

    private void adjustContractForSchedules(PurchaseContract contract) {
        // 撤销关联的所有计划，避免合同中已经删除掉某些采购计划
        var schedules = materialScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(MaterialSchedule::releaseContract);

        // 合同中所有剩下的计划签订到此合同中
        for (var item : CollectionUtils.emptyIfNull(contract.getItems())) {
            var scheduleId = item.getScheduleId();
            var schedule = materialScheduleRepository.require(scheduleId);
            applySchedule(schedule, contract);
        }
    }

    public void generateEntries(PurchaseContract contract) {
        var scheduleIds = contract.getItems().stream()
            .map(PurchaseContractItem::getScheduleId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        if (scheduleIds.isEmpty()) {
            contract.setEntries(new ArrayList<>());
            return;
        }

        var schedules = materialScheduleRepository.findAllById(scheduleIds);
        if (schedules.isEmpty()) {
            return;
        }

        var groupedMap = new LinkedHashMap<String, List<MaterialSchedule>>();
        for (MaterialSchedule schedule : schedules) {
            String key = buildEntryKey(schedule);
            groupedMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
        }

        var entries = new ArrayList<PurchaseContractEntry>();
        for (Map.Entry<String, List<MaterialSchedule>> entry : groupedMap.entrySet()) {
            var scheduleList = entry.getValue();
            var firstSchedule = scheduleList.get(0);
            var entryEntity = new PurchaseContractEntry();
            entryEntity.setPurchaseContract(contract);
            entryEntity.setMaterial(firstSchedule.getMaterial());
            entryEntity.setSupplier(firstSchedule.getSupplier());
            entryEntity.setMaterialColor(firstSchedule.getMaterialColor());
            entryEntity.setMaterialSize(firstSchedule.getMaterialSize());
            entryEntity.setUnitPrice(firstSchedule.getUnitPrice());
            entryEntity.setBulkOrderId(firstSchedule.getBulkOrderId());

            var totalQuantity = scheduleList.stream()
                .map(MaterialSchedule::getQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            entryEntity.setQuantity(totalQuantity);

            var totalAmountWithTax = scheduleList.stream()
                .filter(schedule -> schedule.getUnitPrice() != null && schedule.getQuantity() != null)
                .map(schedule -> schedule.getUnitPrice().multiply(schedule.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);

            var taxRate = contract.getTaxRate();
            entryEntity.setAmount(PurchaseContractAmount.create(totalAmountWithTax, taxRate));

            entries.add(entryEntity);
        }

        contract.setEntries(entries);
    }

    private String buildEntryKey(MaterialSchedule schedule) {
        return String.join("-", Arrays.asList(
            String.valueOf(schedule.getBulkOrderId()),
            String.valueOf(schedule.getMaterial().getId()),
            String.valueOf(schedule.getSupplier().getId()),
            schedule.getMaterialColor() != null ? DomainUtils.normalizeColor(schedule.getMaterialColor()) : "",
            schedule.getMaterialSize() != null ? DomainUtils.normalizeSize(schedule.getMaterialSize()) : "",
            schedule.getUnitPrice() != null ? schedule.getUnitPrice().toString() : ""
        ));
    }
}

