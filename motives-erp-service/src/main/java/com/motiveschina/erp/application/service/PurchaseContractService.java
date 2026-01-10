package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.application.model.query.PurchaseContractQuery;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final MaterialPlanManager materialPlanManager;
    private final SettlementManager settlementManager;
    private final FactoryRepository factoryRepository;

    @Transactional(readOnly = true)
    public Page<PurchaseContract> query(PurchaseContractQuery query, Pageable pageable) {
        var filter = PurchaseContractFilter.builder()
            .supplierId(query.getSupplierId())
            .customerId(query.getCustomerId())
            .materialCategory(query.getMaterialCategory())
            .materialSource(query.getMaterialSource())
            .purpose(query.getPurpose())
            .companyProfileId(query.getCompanyProfileId())
            .status(query.getStatus())
            .settlementStatus(query.getSettlementStatus())
            .no(query.getNo())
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

        contract.setMaterialSource(dto.getMaterialSource());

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
        summary(contract);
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
    public PurchaseContract submit(Long id) throws Exception {
        var contract = purchaseContractRepository.require(id);
        contract.submit();
        generateContractFileIfPossible(contract);
        purchaseContractRepository.save(contract);

        var schedules = materialScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(schedule -> materialPlanManager.signupContractForSchedule(schedule, contract));

        // 生成结算单
        settlementManager.generatePurchaseSettlement(contract);
        return contract;
    }
    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract review(Long id)  {
        var contract = purchaseContractRepository.require(id);
        contract.review();
        approvalManager.startPurchaseProcessInstance(contract);
        purchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract revoke(Long id) {
        var contract = purchaseContractRepository.require(id);
        contract.revoke();
        purchaseContractRepository.save(contract);

        var schedules = materialScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(schedule -> materialPlanManager.signupContractForSchedule(schedule, contract));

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
            materialPlanManager.signupContractForSchedule(schedule, contract);
        }

        contract.tidy();
        summary(contract);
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
        summary(contract);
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

//    private void adjustContractForSchedules(PurchaseContract contract) {
//        // 撤销关联的所有计划，避免合同中已经删除掉某些采购计划
//        var schedules = materialScheduleRepository.findByContractId(contract.getId());
//        schedules.forEach(MaterialSchedule::releaseContract);
//
//        // 合同中所有剩下的计划签订到此合同中
//        for (var item : CollectionUtils.emptyIfNull(contract.getItems())) {
//            var scheduleId = item.getScheduleId();
//            var schedule = materialScheduleRepository.require(scheduleId);
//            materialPlanManager.signupContractForSchedule(schedule, contract);
//        }
//    }

    public void summary(PurchaseContract contract) {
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

        var entries = schedules.stream()
            .map(schedule -> PurchaseContractEntry.fromSchedule(contract, schedule))
            .collect(Collectors.groupingBy(PurchaseContractEntry::key))
            .values()
            .stream()
            .map(entryList -> entryList.stream()
                .reduce(PurchaseContractEntry::merge)
                .orElse(null))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        contract.setEntries(entries);

        var factoryIdsFromSchedules = schedules.stream()
            .map(MaterialSchedule::getReceiveFactory)
            .filter(Objects::nonNull)
            .map(Factory::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        var existingReceiveFactories = contract.getReceiveFactories() != null
            ? contract.getReceiveFactories().stream()
            .collect(Collectors.toMap(
                factory -> factory.getFactory().getId(),
                factory -> factory,
                (existing, replacement) -> existing
            ))
            : new java.util.HashMap<Long, PurchaseContractReceiveFactory>();

        var finalReceiveFactories = new ArrayList<PurchaseContractReceiveFactory>();

        for (var factoryId : factoryIdsFromSchedules) {
            var existingFactory = existingReceiveFactories.get(factoryId);
            if (existingFactory != null) {
                finalReceiveFactories.add(existingFactory);
            } else {
                var schedule = schedules.stream()
                    .filter(s -> s.getReceiveFactory() != null && Objects.equals(s.getReceiveFactory().getId(), factoryId))
                    .findFirst()
                    .orElse(null);
                if (schedule != null) {
                    var newFactory = PurchaseContractReceiveFactory.fromSchedule(contract, schedule);
                    if (newFactory != null) {
                        finalReceiveFactories.add(newFactory);
                    }
                }
            }
        }

        contract.setReceiveFactories(finalReceiveFactories);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract saveReceiveFactories(Long contractId, List<PurchaseContractReceiveFactoryDto> dtos) {
        var contract = purchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.getStatus() == PurchaseContractStatus.DRAFT || contract.getStatus() == PurchaseContractStatus.REVOKED, PurchaseContract.INVALID_STATUS);

        for (var dto : dtos) {
            if (dto.getId() != null) {
                var receiveFactory = contract.getReceiveFactories().stream()
                    .filter(f -> Objects.equals(f.getId(), dto.getId()))
                    .findFirst()
                    .orElse(null);

                if (receiveFactory != null) {
                    if (dto.getFactoryId() != null) {
                        var factory = factoryRepository.require(dto.getFactoryId());
                        receiveFactory.setFactory(factory);
                    }
                    receiveFactory.setContactName(dto.getContactName());
                    receiveFactory.setContactPhone(dto.getContactPhone());
                    receiveFactory.setAddress(dto.getAddress());
                    receiveFactory.setRemark(dto.getRemark());
                }
            }
        }

        purchaseContractRepository.save(contract);
        return contract;
    }

}

