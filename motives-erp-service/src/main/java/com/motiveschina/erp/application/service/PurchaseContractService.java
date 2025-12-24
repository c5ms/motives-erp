package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.query.PurchaseContractQuery;
import com.motiveschina.erp.application.service.support.FileManager;
import com.motiveschina.erp.application.service.support.MaterialPlanManagerV2;
import com.motiveschina.erp.application.service.support.MaterialScheduleItemAggregator;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.plan.materialv2.MaterialSchedule;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleRepository;
import com.motiveschina.erp.application.model.dto.PurchaseOtherFeeDto;
import com.motiveschina.erp.domain.purchasev2.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseContractService {

    private final PurchaseContractRepository purchaseContractRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final SupplierRepository supplierRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final PurchaseContractGenerator purchaseContractGenerator;
    private final FileManager fileManager;
    private final MaterialPlanManagerV2 materialPlanManagerV2;
    private final PurchaseOtherFeeRepository purchaseOtherFeeRepository;
    private final MaterialScheduleItemAggregator materialScheduleItemAggregator;
    private final PurchaseContractSummaryRepository purchaseContractSummaryRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;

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
            contract.setNo(ServiceUtils.nextNo(NoType.PURCHASE_CONTRACT));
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
        var allSchedules = materialScheduleRepository.findBySupplierIdAndContracted(contract.getSupplier().getId(), false);

        if (contract.getItems() == null || contract.getItems().isEmpty()) {
            return allSchedules;
        }

        var existingScheduleIds = contract.getItems().stream()
            .map(PurchaseContractItem::getScheduleId)
            .filter(java.util.Objects::nonNull)
            .collect(java.util.stream.Collectors.toSet());

        return allSchedules.stream()
            .filter(schedule -> !existingScheduleIds.contains(schedule.getId()))
            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseContract addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = purchaseContractRepository.require(contractId);
        var schedules = scheduleIds.stream()
            .map(materialScheduleRepository::require)
            .collect(Collectors.toList());
        contract.addItemsFromSchedules(schedules);
        var savedContract = purchaseContractRepository.save(contract);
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
    public List<Long> listAvailableSalesOrderIds(Long contractId) {
        var contract = purchaseContractRepository.require(contractId);
        return contract.getItems().stream()
            .map(PurchaseContractItem::getSalesOrderId)
            .filter(Objects::nonNull)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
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

        var summaryDtos = materialScheduleItemAggregator.aggregateItems(contract);
        if (CollectionUtils.isEmpty(summaryDtos)) {
            return;
        }

        var summaries = summaryDtos.stream()
            .map(dto -> {
                var summary = new PurchaseContractSummary();
                summary.setPurchaseContract(contract);
                if (dto.getSupplierMaterialId() != null) {
                    supplierMaterialRepository.findById(dto.getSupplierMaterialId()).ifPresent(summary::setSupplierMaterial);
                }
                summary.setSupplierMaterialColor(dto.getSupplierMaterialColor());
                summary.setPrice(dto.getPrice());
                summary.setQuantity(dto.getQuantity());
                summary.calculateFee(contract.getTaxRate());
                return summary;
            })
            .toList();
        contract.getSummaries().addAll(purchaseContractSummaryRepository.saveAll(summaries));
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

