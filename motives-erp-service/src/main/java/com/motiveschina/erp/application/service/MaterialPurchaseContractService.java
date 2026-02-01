package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseContractQuery;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.material.contract.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractItemRepository materialPurchaseContractItemRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final MaterialManager materialManager;
    private final SettlementManager settlementManager;
    private final FactoryRepository factoryRepository;
    private final ApprovalManager approvalManager;
    private final PurchaseManager purchaseManager;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContract> query(MaterialPurchaseContractQuery query, Pageable pageable) {
        var filter = MaterialPurchaseContractFilter.builder()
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
        return materialPurchaseContractRepository.findAll(filter.toSpec(), pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract save(MaterialPurchaseContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(materialPurchaseContractRepository::require)
            .orElseGet(MaterialPurchaseContract::new);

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
        materialPurchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");
        materialPurchaseContractRepository.delete(contract);

        var schedules = materialPurchaseRepository.findByContractId(contract.getId());
        schedules.forEach(MaterialPurchase::releaseContract);
        materialPurchaseRepository.saveAll(schedules);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract review(Long id) throws Exception {
        var contract = materialPurchaseContractRepository.require(id);
        contract.review();
        approvalManager.startReview(contract);
        materialPurchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract revoke(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        contract.revoke();
        materialPurchaseContractRepository.save(contract);

        var schedules = materialPurchaseRepository.findByContractId(contract.getId());
        schedules.forEach(schedule -> materialManager.signupContract(schedule, contract));

        settlementManager.invalidatePurchaseSettlement(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract regenerateContract(Long id) throws Exception {
        var contract = materialPurchaseContractRepository.require(id);
        purchaseManager.generateContractFileIfPossible(contract);
        return materialPurchaseContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchase> queryAvailableSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var filteredSchedules = materialPurchaseRepository.findBySupplierIdAndContractIdIsNull(contract.getSupplier().getId());
        return filteredSchedules.stream()
            .filter(contract::isMatch)
            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var schedules = materialPurchaseRepository.findAllById(scheduleIds)
            .stream()
            .filter(contract::isMatch)
            .toList();

        contract.addItems(schedules);

        for (MaterialPurchase schedule : schedules) {
            materialManager.signupContract(schedule, contract);
        }

        contract.tidy();
        summary(contract);
        materialPurchaseContractRepository.save(contract);

        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract removeItem(Long contractId, Long itemId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var removed = contract.removeItem(itemId);

        removed.ifPresent(item -> {
            var schedule = materialPurchaseRepository.require(item.getPurchaseId());
            schedule.releaseContract();
            materialPurchaseRepository.save(schedule);
        });

        contract.tidy();
        summary(contract);
        materialPurchaseContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractItemFee saveItemFee(Long contractId, PurchaseContractItemFeeDto dto) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var item = contract.getItem(dto.getPurchaseContractItemId()).orElseThrow(() -> BusinessException.of("合同项必须属于指定的合同"));

        var fee = Optional.ofNullable(dto.getId())
            .flatMap(id -> item.getFees().stream().filter(f -> Objects.equals(f.getId(), id)).findFirst())
            .orElseGet(() -> {
                var newFee = new MaterialPurchaseContractItemFee();
                newFee.setMaterialPurchaseContractItem(item);
                newFee.setBulkOrderId(item.getBulkOrderId());
                item.getFees().add(newFee);
                return newFee;
            });

        fee.setFeeType(dto.getFeeType());
        fee.setAmount(dto.getAmount());
        fee.setRemark(dto.getRemark());

        contract.tidy();
        materialPurchaseContractRepository.save(contract);
        return fee;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItemFee(Long contractId, Long itemId, Long feeId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var item = materialPurchaseContractItemRepository.require(itemId);
        AssertionUtils.must(Objects.equals(item.getMaterialPurchaseContract().getId(), contractId), "合同项必须属于指定的合同");

        if (item.getFees() != null) {
            item.getFees().removeIf(f -> Objects.equals(f.getId(), feeId));
        }

        contract.tidy();
        materialPurchaseContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseContractItemFee> listItemFees(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        return contract.getItems().stream()
            .flatMap(item -> item.getFees() != null ? item.getFees().stream() : java.util.stream.Stream.empty())
            .collect(Collectors.toList());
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

    public void summary(MaterialPurchaseContract contract) {
        var scheduleIds = contract.getItems().stream()
            .map(MaterialPurchaseContractItem::getPurchaseId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        if (scheduleIds.isEmpty()) {
            contract.setEntries(new ArrayList<>());
            return;
        }

        var schedules = materialPurchaseRepository.findAllById(scheduleIds);
        if (schedules.isEmpty()) {
            return;
        }

        var entries = schedules.stream()
            .map(schedule -> MaterialPurchaseContractEntry.from(contract, schedule))
            .collect(Collectors.groupingBy(MaterialPurchaseContractEntry::key))
            .values()
            .stream()
            .map(entryList -> entryList.stream()
                .reduce(MaterialPurchaseContractEntry::merge)
                .orElse(null))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        contract.setEntries(entries);

        var factoryIdsFromSchedules = schedules.stream()
            .map(MaterialPurchase::getReceiveFactory)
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
            : new java.util.HashMap<Long, MaterialPurchaseContractReceiveFactory>();

        var finalReceiveFactories = new ArrayList<MaterialPurchaseContractReceiveFactory>();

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
                    var newFactory = MaterialPurchaseContractReceiveFactory.from(contract, schedule);
                    if (newFactory != null) {
                        finalReceiveFactories.add(newFactory);
                    }
                }
            }
        }

        contract.setReceiveFactories(finalReceiveFactories);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract saveReceiveFactories(Long contractId, List<PurchaseContractReceiveFactoryDto> dtos) {
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT || contract.getStatus() == MaterialPurchaseContractStatus.REVOKED, "合同状态无效");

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

        materialPurchaseContractRepository.save(contract);
        return contract;
    }

}

