package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseContractQuery;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.material.contract.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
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
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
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

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContract> search(String keyword, Pageable pageable) {
        Specifications<MaterialPurchaseContract> spec = Specifications.query(MaterialPurchaseContract.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.like(root.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + keyword + "%"));
        return materialPurchaseContractRepository.findAll(spec.getSpec(), pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContract save(MaterialPurchaseContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(materialPurchaseContractRepository::require)
            .orElseGet(MaterialPurchaseContract::new);

        if (contract.isNew()) {
            AssertionUtils.must(dto.getSupplierId() != null, "供应商ID不能为空");
            contract.setSupplier(supplierRepository.require(dto.getSupplierId()));
            contract.setNo(ServiceUtils.nextNo(NoType.MATERIAL_PURCHASE_CONTRACT));
        }
        contract.setCustomer(Optional.ofNullable(dto.getCustomerId()).map(customerRepository::require).orElse(null));
        contract.setCompanyProfile(Optional.ofNullable(dto.getCompanyProfileId()).map(companyProfileRepository::require).orElse(null));
        var clause = Optional.ofNullable(dto.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(clause != null ? clause.getContent() : dto.getClauseContent());

        contract.setSigningPlace(dto.getSigningPlace());
        contract.setPaymentMethod(dto.getPaymentMethod());
        contract.setTaxRate(contract.isNew() && dto.getTaxRate() == null ? java.math.BigDecimal.ZERO : dto.getTaxRate());
        contract.setCurrency(contract.isNew() && (dto.getCurrency() == null || dto.getCurrency().isBlank()) ? "CNY" : (dto.getCurrency() != null && !dto.getCurrency().isBlank() ? dto.getCurrency() : null));
        contract.setMaterialCategory(dto.getMaterialCategory());
        contract.setMaterialSource(dto.getMaterialSource());
        contract.setPurpose(dto.getPurpose());
        contract.setContractTerm(dto.getContractTerm());
        contract.setIncoterms(dto.getIncoterms());
        contract.setLightSource(dto.getLightSource());

        AssertionUtils.must(!contract.isNew() || dto.getPurpose() != null, "采购目的必填");
        AssertionUtils.must(!contract.isNew() || (dto.getContractTerm() != null && !dto.getContractTerm().isBlank()), "合同账期必填");
        AssertionUtils.must(!contract.isNew() || (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()), "价格条款必填");

        contract.tidy();
        materialManager.summary(contract);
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
        purchaseManager.revokeContract(contract);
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
            purchaseManager.signupContract(schedule, contract);
        }
        contract.tidy();
        materialManager.summary(contract);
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
        materialManager.summary(contract);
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
        contract.getItem(itemId).ifPresent(item -> item.getFees().removeIf(f -> Objects.equals(f.getId(), feeId)));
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

