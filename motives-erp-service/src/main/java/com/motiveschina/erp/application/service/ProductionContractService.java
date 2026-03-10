package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionContractConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.ProductionContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.schedule.*;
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
    private final BulkOrderRepository bulkOrderRepository;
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
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionContract.Fields.productionFactory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionContract.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionContract.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ProductionContract.Fields.no), "%" + query.getNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = q.subquery(Integer.class);
                var subRoot = sub.from(ProductionSchedule.class);
                sub.select(b.literal(1));
                sub.where(
                    b.equal(subRoot.get("contract"), root),
                    b.like(subRoot.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%")
                );
                return b.exists(sub);
            })
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> {
                var sub = q.subquery(Integer.class);
                var subRoot = sub.from(ProductionSchedule.class);
                sub.select(b.literal(1));
                sub.where(
                    b.equal(subRoot.get("contract"), root),
                    b.equal(subRoot.get("bulkOrder").get("style").get("id"), query.getStyleId())
                );
                return b.exists(sub);
            })
            .getSpec();
        return productionContractRepository.findAll(spec, pageable).map(productionContractConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto save(ProductionContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(productionContractRepository::require)
            .orElseGet(ProductionContract::new);

        if (contract.isNew()) {
            contract.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PRODUCTION_CONTRACT));
            contract.setTaxRate(BigDecimal.valueOf(13));
        }

        contract.setPaymentFactory(dto.getPaymentFactoryId() != null ? factoryRepository.require(dto.getPaymentFactoryId()) : null);
        contract.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        contract.setCompany(dto.getCompanyId() != null ? companyRepository.require(dto.getCompanyId()) : null);
        contract.setProductionFactory(dto.getProductionFactoryId() != null?factoryRepository.require(dto.getProductionFactoryId()) : null);

        if (dto.getClauseId() != null) {
            var clause = clauseRepository.require(dto.getClauseId());
            contract.setClause(clause);
            contract.setClauseContent(clause.getContent());
        }

        contract.setClauseContent(dto.getClauseContent());
        contract.setSigningPlace(dto.getSigningPlace());
        contract.setSigningDate(dto.getSigningDate());
        contract.setTaxRate(dto.getTaxRate() != null ? dto.getTaxRate() : BigDecimal.ZERO);
        contract.setPaymentMethod(dto.getPaymentMethod());
        contract.setPaymentCurrency(dto.getPaymentCurrency());
        contract.setPaymentTerm(dto.getPaymentTerm());

        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = productionContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");

        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        for (var schedule : schedules) {
            schedule.clearContract();
            schedule.tidy();
        }
        productionScheduleRepository.saveAll(schedules);

        productionContractRepository.delete(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto submit(Long id) throws Exception {
        var contract = productionContractRepository.require(id);
        var schedules = productionScheduleRepository.findByContractId(contract.getId());

        AssertionUtils.must(!schedules.isEmpty(), "请添加排产");
        AssertionUtils.must(contract.getCustomer() != null, "客户未设置");
        AssertionUtils.must(contract.getCompany() != null, "往来帐户未设置");
        AssertionUtils.must(contract.getProductionFactory() != null, "生产工厂未设置");
        AssertionUtils.must(contract.getPaymentFactory() != null, "收款工厂未设置");
        AssertionUtils.must(StringUtils.isNotBlank(contract.getClauseContent()), "合同条款未设置");
        AssertionUtils.must(contract.getStatus() == ProductionContractStatus.DRAFT || contract.getStatus() == ProductionContractStatus.REVOKED, "加工合同状态无效");

        for (ProductionSchedule schedule : schedules) {
            AssertionUtils.must(schedule.getQuantity() != null && schedule.getQuantity() > 0, "排产 [" + schedule.getId() + "] 数量必须大于 0");
            AssertionUtils.must(schedule.getCurrency().equals(contract.getPaymentCurrency()), "排产 [" + schedule.getId() + "] 币种不一致");
            AssertionUtils.must(schedule.getUnitPrice() != null, "排产单价不能未空");
            AssertionUtils.must(schedule.getFactory() != null && schedule.getFactory().hasTheSameId(contract.getProductionFactory()), "排产 [" + schedule.getId() + "] 的生产工厂与合同生产工厂不一致");
        }

        contract.setStatus(ProductionContractStatus.EFFECTIVE);
        productionManager.generateContractFileIfPossible(contract);
        adjustContractForSchedules(contract);

        settlementManager.generateProductionSettlement(contract);
        return productionContractConverter.toDto(productionContractRepository.save(contract));
    }

    private void adjustContractForSchedules(ProductionContract contract) {
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        for (var schedule : schedules) {
            schedule.setContract(contract);
            schedule.tidy();
            productionScheduleRepository.save(schedule);
        }
        contract.tidy(schedules);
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
        return productionScheduleRepository.findAvailableForContract(
            contract.getProductionFactory().getId(),
            contract.getCustomer().getId()
        ).stream().map(productionScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listSchedules(Long contractId) {
        var contract = productionContractRepository.require(contractId);
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        return schedules.stream().map(productionScheduleConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = productionContractRepository.require(contractId);
        var schedules = productionScheduleRepository.findAllById(scheduleIds);
        AssertionUtils.must(contract.getStatus() == ProductionContractStatus.DRAFT || contract.getStatus() == ProductionContractStatus.REVOKED, "加工合同状态无效");
        for (ProductionSchedule schedule1 : schedules) {
            AssertionUtils.must(Objects.equals(schedule1.getFactory().getId(), contract.getProductionFactory().getId()), "加工厂不一致，无法加入合同");
            AssertionUtils.must(Objects.isNull(schedule1.getCurrency()) || Objects.equals(schedule1.getCurrency(), contract.getPaymentCurrency()), "无法添加与当前合同付款币种不一致的排产");
            schedule1.setCurrency(contract.getPaymentCurrency());
            schedule1.setContract(contract);
        }

        for (var schedule : schedules) {
            schedule.tidy();
            productionScheduleRepository.save(schedule);
        }

        var allSchedules = productionScheduleRepository.findByContractId(contract.getId());
        contract.tidy(allSchedules);

        productionContractRepository.save(contract);
        return productionContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto removeItem(Long contractId, Long scheduleId) {
        var contract = productionContractRepository.require(contractId);

        var schedule = productionScheduleRepository.require(scheduleId);
        AssertionUtils.must(schedule.getContract() != null, "排产必须绑定合同");
        AssertionUtils.must(Objects.equals(schedule.getContract().getId(), contractId), "排产必须属于指定的合同");
        schedule.clearContract();
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        var allSchedules = productionScheduleRepository.findByContractId(contract.getId());
        contract.tidy(allSchedules);

        productionContractRepository.save(contract);
        return productionContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractDto updateItems(Long contractId, List<ProductionScheduleDto> itemDtos) {
        var contract = productionContractRepository.require(contractId);
        updateItems(contract, itemDtos);
        productionContractRepository.save(contract);
        return productionContractConverter.toDto(contract);
    }

    public void updateItems(ProductionContract contract, List<ProductionScheduleDto> itemDtos) {
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        for (var itemDto : itemDtos) {
            if (itemDto.getId() == null) {
                continue;
            }
            schedules.stream()
                .filter(schedule -> Objects.equals(schedule.getId(), itemDto.getId()))
                .findFirst()
                .ifPresent(schedule -> {
                    if (itemDto.getQuantity() != null) {
                        schedule.setQuantity(itemDto.getQuantity());
                    }
                    if (itemDto.getUnitPrice() != null) {
                        schedule.setUnitPrice(itemDto.getUnitPrice());
                    }
                    if (itemDto.getCurrency() != null) {
                        schedule.setCurrency(itemDto.getCurrency());
                    }
                    if (itemDto.getDeliveryDate() != null) {
                        schedule.setDeliveryDate(itemDto.getDeliveryDate());
                    }
                    schedule.tidy();
                    productionScheduleRepository.save(schedule);
                });
        }
        var allSchedules = productionScheduleRepository.findByContractId(contract.getId());
        contract.tidy(allSchedules);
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

    @Transactional(rollbackFor = Exception.class)
    public ProductionContractFeeDto saveItemFee(Long contractId, ProductionContractFeeDto dto) {
        var contract = productionContractRepository.require(contractId);
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        var schedule = schedules.stream()
            .filter(s -> Objects.equals(s.getId(), dto.getScheduleId()))
            .findFirst()
            .orElseThrow(() -> new com.motiveschina.erp.framework.core.BusinessException("ERROR", "排产必须属于指定的合同"));

        var fee = Optional.ofNullable(dto.getId())
            .flatMap(id -> schedule.getFees().stream().filter(f -> Objects.equals(f.getId(), id)).findFirst())
            .orElseGet(() -> {
                var newFee = new ProductionContractFee();
                newFee.setSchedule(schedule);
                newFee.setBulkOrderId(schedule.getBulkOrder().getId());
                schedule.getFees().add(newFee);
                return newFee;
            });

        fee.setFeeType(dto.getFeeType());
        fee.setAmount(dto.getAmount());
        fee.setRemark(dto.getRemark());

        schedule.tidy();
        productionScheduleRepository.save(schedule);

        var allSchedules = productionScheduleRepository.findByContractId(contract.getId());
        contract.tidy(allSchedules);
        productionContractRepository.save(contract);
        return productionContractConverter.toDto(fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItemFee(Long contractId, Long scheduleId, Long feeId) {
        var contract = productionContractRepository.require(contractId);
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        var schedule = schedules.stream()
            .filter(s -> Objects.equals(s.getId(), scheduleId))
            .findFirst()
            .orElseThrow(() -> new com.motiveschina.erp.framework.core.BusinessException("ERROR", "排产必须属于指定的合同"));

        schedule.removeFee(feeId);
        productionScheduleRepository.save(schedule);

        var allSchedules = productionScheduleRepository.findByContractId(contract.getId());
        contract.tidy(allSchedules);
        productionContractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<ProductionContractFeeDto> listItemFees(Long contractId) {
        var schedules = productionScheduleRepository.findByContractId(contractId);
        return schedules.stream()
            .flatMap(schedule -> schedule.getFees() != null ? schedule.getFees().stream() : Stream.empty())
            .map(productionContractConverter::toDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ProductionContractDto> getById(Long id) {
        return productionContractRepository.findById(id).map(productionContractConverter::toDto);
    }
}
