package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionContractConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.ProductionContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
import com.motiveschina.erp.domain.production.contract.ProductionContractStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.sys.clause.ClauseRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
    private final CompanyRepository companyRepository;
    private final ClauseRepository clauseRepository;
    private final ProductionManager productionManager;
    private final SettlementManager settlementManager;
    private final ProductionContractConverter productionContractConverter;
    private final ProductionScheduleConverter productionScheduleConverter;

    @Transactional(readOnly = true)
    public Page<ProductionContractDto> query(ProductionContractQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionContract.class)
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionContract.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionContract.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionContract.Fields.status), query.getStatus()))
            .getSpec();
        return productionContractRepository.findAll(spec, pageable).map(productionContractConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto save(ProductionContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(productionContractRepository::require)
            .orElseGet(ProductionContract::new);

        if (contract.isNew()) {
            var factory = factoryRepository.require(dto.getFactoryId());
            contract.setFactory(factory);
            contract.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PRODUCTION_CONTRACT));
            contract.setTaxRate(BigDecimal.valueOf(13));
        }

        if (dto.getCustomerId() != null) {
            var customer = customerRepository.require(dto.getCustomerId());
            contract.setCustomer(customer);
        }

        if (dto.getCompanyId() != null) {
            var company = companyRepository.require(dto.getCompanyId());
            contract.setCompany(company);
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
        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = productionContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");
        productionContractRepository.delete(contract);

        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(ProductionSchedule::releaseContract);
        productionScheduleRepository.saveAll(schedules);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto submit(Long id) throws Exception {
        var contract = productionContractRepository.require(id);
        contract.submit();
        productionManager.generateContractFileIfPossible(contract);
        adjustContractForSchedules(contract);

        settlementManager.generateProductionSettlement(contract);
        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto revoke(Long id) {
        var contract = productionContractRepository.require(id);
        contract.revoke();
        adjustContractForSchedules(contract);

        settlementManager.invalidateProductionSettlement(contract);
        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> queryAvailableSchedules(Long contractId) {
        var contract = productionContractRepository.require(contractId);
        return productionScheduleRepository.findByFactoryIdAndContractStatusAndCustomerId(
            contract.getFactory().getId(),
            CompleteStatus.PENDING,
            contract.getCustomer().getId()
        ).stream().map(productionScheduleConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = productionContractRepository.require(contractId);
        var schedules = productionScheduleRepository.findAllById(scheduleIds);
        contract.addItemsFromSchedules(schedules);
        productionContractRepository.save(contract);
        adjustContractForSchedules(contract);
        return productionContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto removeItem(Long contractId, Long itemId) {
        var contract = productionContractRepository.require(contractId);
        contract.removeItem(itemId);
        productionContractRepository.save(contract);
        adjustContractForSchedules(contract);
        return productionContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto updateItems(Long contractId, List<ProductionContractItemDto> itemDtos) {
        var contract = productionContractRepository.require(contractId);
        updateItems(contract, itemDtos);
        productionContractRepository.save(contract);
        return productionContractConverter.toDto(contract);
    }

    public void updateItems(ProductionContract contract, List<ProductionContractItemDto> itemDtos) {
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
    public ProductionContractDto saveClause(Long contractId, ProductionContractUpdateClauseCommand command) throws Exception {
        var contract = productionContractRepository.require(contractId);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可修改条款");
        var clause = Optional.ofNullable(command.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(StringUtils.firstNonBlank(command.getClauseContent(), clause != null ? clause.getContent() : ""));
        productionManager.generateContractFileIfPossible(contract);
        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto regenerateContract(Long contractId) throws Exception {
        var contract = productionContractRepository.require(contractId);
        productionManager.generateContractFileIfPossible(contract);
        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    private void applySchedule(ProductionSchedule schedule, ProductionContract contract) {
        if (contract.getStatus() == ProductionContractStatus.EFFECTIVE) {
            schedule.signupContract(contract.getId(), contract.getNo().toString(), CompleteStatus.COMPLETED);
        }
        if (contract.getStatus() == ProductionContractStatus.DRAFT) {
            schedule.signupContract(contract.getId(), contract.getNo().toString(), CompleteStatus.ONGOING);
        }
        if (contract.getStatus() == ProductionContractStatus.REVOKED) {
            schedule.signupContract(contract.getId(), contract.getNo().toString(), CompleteStatus.ONGOING);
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
    public ProductionContractItemFeeDto saveItemFee(Long contractId, ProductionContractItemFeeDto dto) {
        var contract = productionContractRepository.require(contractId);
        var item = contract.getItems().stream()
            .filter(i -> Objects.equals(i.getId(), dto.getProductionContractItemId()))
            .findFirst()
            .orElseThrow(() -> new com.motiveschina.erp.framework.core.BusinessException("ERROR", "合同项必须属于指定的合同"));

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
        return productionContractConverter.toItemFeeDto(fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItemFee(Long contractId, Long itemId, Long feeId) {
        var contract = productionContractRepository.require(contractId);
        var item = contract.getItems().stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .orElseThrow(() -> new com.motiveschina.erp.framework.core.BusinessException("ERROR", "合同项必须属于指定的合同"));

        if (item.getFees() != null) {
            item.getFees().removeIf(f -> Objects.equals(f.getId(), feeId));
        }

        contract.tidy();
        productionContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<ProductionContractItemFeeDto> listItemFees(Long contractId) {
        var contract = productionContractRepository.require(contractId);
        return contract.getItems().stream()
            .flatMap(item -> item.getFees() != null ? item.getFees().stream() : Stream.empty())
            .map(productionContractConverter::toItemFeeDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ProductionContractDto> getById(Long id) {
        return productionContractRepository.findById(id).map(productionContractConverter::toDto);
    }
}
