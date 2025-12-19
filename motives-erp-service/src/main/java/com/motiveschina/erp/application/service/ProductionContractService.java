package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.support.FileManager;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.file.SysFileRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import com.motiveschina.erp.domain.production.ProductionContract;
import com.motiveschina.erp.domain.production.ProductionContractFilter;
import com.motiveschina.erp.domain.production.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.ProductionContractRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductionContractService {

    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryRepository factoryRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final SysFileRepository sysFileRepository;
    private final ProductionContractGenerator productionContractGenerator;
    private final FileManager fileManager;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(readOnly = true)
    public Page<ProductionContract> query(ProductionContractQuery query, Pageable pageable) {
        var filter = ProductionContractFilter.builder()
            .factoryId(query.getFactoryId())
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

        if (dto.getCompanyProfileId() != null) {
            var companyProfile = companyProfileRepository.require(dto.getCompanyProfileId());
            contract.setCompanyProfile(companyProfile);
        }

        if (dto.getClauseId() != null) {
            var clause = clauseRepository.require(dto.getClauseId());
            contract.setClause(clause);
            if (clause.getContent() != null) {
                contract.setClauseContent(clause.getContent());
            }
        }

        if (dto.getClauseContent() != null) {
            contract.setClauseContent(dto.getClauseContent());
        }

        if (dto.getContractFileId() != null) {
            var contractFile = sysFileRepository.require(dto.getContractFileId());
            contract.setContractFile(contractFile);
        }

        contract.setSigningPlace(dto.getSigningPlace());
        contract.setSigningDate(dto.getSigningDate());
        contract.setTaxRate(dto.getTaxRate() != null ? dto.getTaxRate() : BigDecimal.ZERO);
        contract.setPaymentMethod(dto.getPaymentMethod());

        if (dto.getReceivingFactoryId() != null) {
            var receivingFactory = factoryRepository.require(dto.getReceivingFactoryId());
            contract.setReceivingFactory(receivingFactory);
        }

        contract.setPaymentCurrency(dto.getPaymentCurrency());
        contract.setPaymentTerm(dto.getPaymentTerm());

        contract.tidy();
        return productionContractRepository.save(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = productionContractRepository.require(id);
        AssertionUtils.must(contract.getStatus() == com.motiveschina.erp.domain.production.ProductionContractStatus.DRAFT || contract.getStatus() == com.motiveschina.erp.domain.production.ProductionContractStatus.REVOKED, ProductionContract.INVALID_STATUS.message("只有草稿或撤销状态的合同可以删除"));
        productionPlanManager.revoke(contract);
        if (contract.getStatus() == com.motiveschina.erp.domain.production.ProductionContractStatus.DRAFT) {
            productionContractRepository.delete(contract);
        } else {
            contract.softDelete();
            productionContractRepository.save(contract);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract submit(Long id) throws Exception {
        var contract = productionContractRepository.require(id);
        contract.submit();
        generateContractFileIfNecessary( contract);
        productionPlanManager.execute(contract);
        productionContractRepository.save(contract);
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract revoke(Long id) {
        var contract = productionContractRepository.require(id);
        contract.revoke();
        productionContractRepository.save(contract);
        productionPlanManager.revoke(contract);
        return contract;
    }

    @Transactional(readOnly = true)
    public List<ProductionSchedule> queryAvailableSchedules(Long contractId) {
        var contract = productionContractRepository.require(contractId);
        return productionScheduleRepository.findByFactoryIdAndStatusAndContracted(
            contract.getFactory().getId(),
            ProductionScheduleStatus.SUBMITTED,
            false
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = productionContractRepository.require(contractId);
        var schedules = scheduleIds.stream()
            .map(productionScheduleRepository::require)
            .collect(Collectors.toList());
        contract.addItemsFromSchedules(schedules);
        return productionContractRepository.save(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract removeItem(Long contractId, Long itemId) {
        var contract = productionContractRepository.require(contractId);
        contract.removeItem(itemId);
        return productionContractRepository.save(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract regenerateContract(Long contractId) throws Exception {
        var contract = productionContractRepository.require(contractId);
        generateContractFileIfNecessary(contract);
        return productionContractRepository.save(contract);
    }

    private void generateContractFileIfNecessary(ProductionContract contract) throws Exception {
        if (contract.isCompleted()) {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }
}
