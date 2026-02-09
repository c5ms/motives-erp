package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemFeeDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.production.contract.*;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleContractStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ProductionContractService {

    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final ProductionContractGenerator productionContractGenerator;
    private final FileManager fileManager;
    private final SettlementManager settlementManager;

    @Transactional(readOnly = true)
    public Page<ProductionContract> query(ProductionContractQuery query, Pageable pageable) {
        var filter = ProductionContractFilter.builder()
            .factoryId(query.getFactoryId())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return productionContractRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract save(ProductionContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(productionContractRepository::require)
            .orElseGet(ProductionContract::new);

        if (contract.isNew()) {
            var factory = factoryRepository.require(dto.getFactoryId());
            contract.setFactory(factory);
            contract.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_CONTRACT));
            contract.setTaxRate(BigDecimal.valueOf(13));
        }

        if (dto.getCustomerId() != null) {
            var customer = customerRepository.require(dto.getCustomerId());
            contract.setCustomer(customer);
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
        contract.setSigningDate(dto.getSigningDate());
        contract.setTaxRate(dto.getTaxRate() != null ? dto.getTaxRate() : BigDecimal.ZERO);
        contract.setPaymentMethod(dto.getPaymentMethod());
        contract.setPaymentCurrency(dto.getPaymentCurrency());
        contract.setPaymentTerm(dto.getPaymentTerm());

        if (dto.getReceivingFactoryId() != null) {
            var receivingFactory = factoryRepository.require(dto.getReceivingFactoryId());
            contract.setReceivingFactory(receivingFactory);
        }

        contract.tidy();
        return productionContractRepository.save(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = productionContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), ProductionContract.CANNOT_DELETE);
        productionContractRepository.delete(contract);

        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(ProductionSchedule::releaseContract);
        productionScheduleRepository.saveAll(schedules);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract submit(Long id) throws Exception {
        var contract = productionContractRepository.require(id);
        contract.submit();
        generateContractFileIfPossible(contract);
        adjustContractForSchedules(contract);

        settlementManager.generateProductionSettlement(contract);
        productionContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract revoke(Long id) {
        var contract = productionContractRepository.require(id);
        contract.revoke();
        adjustContractForSchedules(contract);

        settlementManager.invalidateProductionSettlement(contract);
        productionContractRepository.save(contract);
        return contract;
    }

    @Transactional(readOnly = true)
    public List<ProductionSchedule> queryAvailableSchedules(Long contractId) {
        var contract = productionContractRepository.require(contractId);
        return productionScheduleRepository.findByFactoryIdAndContractStatusAndCustomerId(
            contract.getFactory().getId(),
            ProductionScheduleContractStatus.PENDING,
            contract.getCustomer().getId()
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = productionContractRepository.require(contractId);
        var schedules = productionScheduleRepository.findAllById(scheduleIds);
        contract.addItemsFromSchedules(schedules);
        productionContractRepository.save(contract);
        adjustContractForSchedules(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract removeItem(Long contractId, Long itemId) {
        var contract = productionContractRepository.require(contractId);
        contract.removeItem(itemId);
        productionContractRepository.save(contract);
        adjustContractForSchedules(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract updateItems(Long contractId, List<ProductionContractItemDto> itemDtos) {
        var contract = productionContractRepository.require(contractId);
        updateItems(contract, itemDtos);
        productionContractRepository.save(contract);
        return contract;
    }

    public void updateItems(ProductionContract contract, List<ProductionContractItemDto> itemDtos) {
        AssertionUtils.must(contract.getStatus() == ProductionContractStatus.DRAFT || contract.getStatus() == ProductionContractStatus.REVOKED, ProductionContract.INVALID_STATUS);
        if (CollectionUtils.isEmpty(itemDtos)) {
            return;
        }
        for (var itemDto : itemDtos) {
            if (itemDto.getId() == null) {
                continue;
            }
            contract.getItems().stream()
                .filter(item -> Objects.equals(item.getId(), itemDto.getId()))
                .findFirst()
                .ifPresent(item -> {
                    if (itemDto.getUnitPrice() != null) {
                        item.setUnitPrice(itemDto.getUnitPrice());
                    }
                    item.tidy();
                });
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract regenerateContract(Long contractId) throws Exception {
        var contract = productionContractRepository.require(contractId);
        generateContractFileIfPossible(contract);
        return productionContractRepository.save(contract);
    }

    private void generateContractFileIfPossible(ProductionContract contract) throws Exception {
        if (contract.isCompleted()) {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }

    private void applySchedule(ProductionSchedule schedule, ProductionContract contract) {
        if (contract.getStatus() == ProductionContractStatus.EFFECTIVE) {
            schedule.signupContract(contract.getId(), contract.getNo().toString(), ProductionScheduleContractStatus.EFFECTIVE);
        }
        if (contract.getStatus() == ProductionContractStatus.DRAFT) {
            schedule.signupContract(contract.getId(), contract.getNo().toString(), ProductionScheduleContractStatus.DRAFT);
        }
        if (contract.getStatus() == ProductionContractStatus.REVOKED) {
            schedule.signupContract(contract.getId(), contract.getNo().toString(), ProductionScheduleContractStatus.DRAFT);
        }
        productionScheduleRepository.save(schedule);
    }


    private void adjustContractForSchedules(ProductionContract contract) {
        // 撤销关联的所有计划，避免合同中已经删除掉某些生产计划
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(ProductionSchedule::releaseContract);

        // 合同中所有剩下的计划签订到此合同中
        if (contract.getItems() != null) {
            for (var item : contract.getItems()) {
                var scheduleId = item.getScheduleId();
                var schedule = productionScheduleRepository.require(scheduleId);
                applySchedule(schedule, contract);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractItemFee saveItemFee(Long contractId, ProductionContractItemFeeDto dto) {
        var contract = productionContractRepository.require(contractId);
        var item = contract.getItems().stream()
            .filter(i -> Objects.equals(i.getId(), dto.getProductionContractItemId()))
            .findFirst()
            .orElseThrow(() -> ProductionContract.INVALID_STATUS.message("合同项必须属于指定的合同").toException());

        var fee = Optional.ofNullable(dto.getId())
            .flatMap(id -> item.getFees().stream().filter(f -> Objects.equals(f.getId(), id)).findFirst())
            .orElseGet(() -> {
                var newFee = new ProductionContractItemFee();
                newFee.setProductionContractItem(item);
                newFee.setBulkOrderId(item.getBulkOrderId());
                item.getFees().add(newFee);
                return newFee;
            });

        fee.setFeeType(dto.getFeeType());
        fee.setAmount(dto.getAmount());
        fee.setRemark(dto.getRemark());

        contract.tidy();
        productionContractRepository.save(contract);
        return fee;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItemFee(Long contractId, Long itemId, Long feeId) {
        var contract = productionContractRepository.require(contractId);
        var item = contract.getItems().stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .orElseThrow(() -> ProductionContract.INVALID_STATUS.message("合同项必须属于指定的合同").toException());

        if (item.getFees() != null) {
            item.getFees().removeIf(f -> Objects.equals(f.getId(), feeId));
        }

        contract.tidy();
        productionContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<ProductionContractItemFee> listItemFees(Long contractId) {
        var contract = productionContractRepository.require(contractId);
        return contract.getItems().stream()
            .flatMap(item -> item.getFees() != null ? item.getFees().stream() : Stream.empty())
            .collect(Collectors.toList());
    }
}
