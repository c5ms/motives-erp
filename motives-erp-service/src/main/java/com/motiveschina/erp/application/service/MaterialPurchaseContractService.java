package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.converter.MaterialPurchaseContractConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseContractFeeConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseFeeConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseScheduleConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.infra.UserPermissionChecker;
import com.motiveschina.erp.application.manager.ReviewManager;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.application.model.command.MaterialPurchaseContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.MaterialPurchaseContractQuery;
import com.motiveschina.erp.domain.material.purchase.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.clause.ClauseRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.BusinessException;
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

@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final ClauseRepository clauseRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;

    private final PurchaseManager purchaseManager;

    private final MaterialPurchaseContractFeeConverter contractFeeConverter;
    private final MaterialPurchaseScheduleConverter materialPurchaseScheduleConverter;
    private final MaterialPurchaseContractConverter materialPurchaseContractConverter;
    private final MaterialPurchaseFeeConverter materialPurchaseFeeConverter;
    private final MaterialPurchaseFeeRepository materialPurchaseFeeRepository;
    private final ReviewManager reviewManager;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> query(MaterialPurchaseContractQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseContract.class)
            .and(Objects.nonNull(query.getSupplierId()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.supplier).get(AbstractDomainRoot.Fields.id), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getMaterialCategory()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.materialCategory), query.getMaterialCategory()))
            .and(Objects.nonNull(query.getIsCustomerSpecified()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.isCustomerSpecified), query.getIsCustomerSpecified()))
            .and(Objects.nonNull(query.getPurpose()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.purpose), query.getPurpose()))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getSettlementStatus()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.settlementStatus), query.getSettlementStatus()))
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, builder) -> builder.like(root.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(materialPurchaseContractConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseContract.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(MaterialPurchaseContract.Fields.no), "%" + keyword + "%")
            )).getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(materialPurchaseContractConverter::toQueryResult);
    }


    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> listSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        return purchaseSchedules.stream().map(materialPurchaseScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseContractEntryDto> listEntries(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var entries = materialPurchaseContractEntryRepository.findByContractId(contract.getId());
        return entries.stream().map(materialPurchaseContractConverter::toEntryDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseContractDto> getById(Long id) {
        return materialPurchaseContractRepository.findById(id).map(materialPurchaseContractConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractEntryDto markEntryCompleted(Long entryId, Boolean completed) {
        var entry = materialPurchaseContractEntryRepository.require(entryId);
        entry.setIsCompleted(completed);
        materialPurchaseContractEntryRepository.save(entry);
        return materialPurchaseContractConverter.toEntryDto(entry);
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> listAvailableForReceipt(String keyword, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseContract.class)
            .and((root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.status), MaterialPurchaseContractStatus.EFFECTIVE))
            .and(StringUtils.isNotBlank(keyword), (root, q, builder) -> builder.or(
                builder.like(root.get(MaterialPurchaseContract.Fields.no), "%" + keyword + "%"),
                builder.like(root.get(MaterialPurchaseContract.Fields.supplier).get("shortName"), "%" + keyword + "%")
            ))
            .getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(materialPurchaseContractConverter::toQueryResult);
    }


    @Transactional(readOnly = true)
    public List<MaterialPurchaseContractFeeDto> listContractFees(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        return contract.getFees().stream().map(contractFeeConverter::toDto).toList();
    }


    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> queryAvailableSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var filteredSchedules = materialPurchaseScheduleRepository.findBySupplierIdAndContractIsNull(contract.getSupplier().getId());
        var matchedSchedules = filteredSchedules.stream().filter(contract::isMatch);
        
        var currentUser = ServiceUtils.getCurrentUser();
        if (UserPermissionChecker.shouldFilterByPurchaseRole(currentUser)) {
            var userPurchaseRoleIds = currentUser.getPurchaseRoleIds();
            if (userPurchaseRoleIds == null || userPurchaseRoleIds.isEmpty()) {
                matchedSchedules = matchedSchedules.filter(s -> s.getPurchaseRole() == null);
            } else {
                matchedSchedules = matchedSchedules.filter(s -> 
                    s.getPurchaseRole() == null || userPurchaseRoleIds.contains(s.getPurchaseRole().getId())
                );
            }
        }
        
        return matchedSchedules.map(materialPurchaseScheduleConverter::toDto).toList();
    }


    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto save(MaterialPurchaseContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(materialPurchaseContractRepository::require)
            .orElseGet(MaterialPurchaseContract::new);

        var clause = Optional.ofNullable(dto.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(StringUtils.firstNonBlank(dto.getClauseContent(), null != clause ? clause.getContent() : ""));
        contract.setSigningPlace(dto.getSigningPlace());
        contract.setSigningDate(dto.getSigningDate());
        contract.setPaymentMethod(dto.getPaymentMethod());
        contract.setTaxRate(dto.getTaxRate());
        contract.setCurrency(dto.getCurrency());
        contract.setMaterialCategory(dto.getMaterialCategory());
        contract.setIsCustomerSpecified(dto.getIsCustomerSpecified());
        contract.setPurpose(dto.getPurpose());
        contract.setPaymentTerm(dto.getPaymentTerm());
        contract.setIncoterms(dto.getIncoterms());
        contract.setLightSource(dto.getLightSource());
        contract.setCompany(companyRepository.require(dto.getCompanyId()));

        if (contract.getCurrency().equals(SystemConstants.CURRENCY_CNY)) {
            contract.setTaxRate(Optional.ofNullable(dto.getTaxRate()).orElse(BigDecimal.valueOf(13)));
        }

        if (contract.isNew()) {
            AssertionUtils.must(dto.getSupplierId() != null, "供应商ID不能为空");
            contract.setSupplier(supplierRepository.require(dto.getSupplierId()));
            contract.setCustomer(customerRepository.require(dto.getCustomerId()));
            contract.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_CONTRACT));
        }

        AssertionUtils.must(!contract.isNew() || dto.getPurpose() != null, "采购目的必填");
        AssertionUtils.must(!contract.isNew() || (dto.getPaymentTerm() != null && !dto.getPaymentTerm().isBlank()), "合同账期必填");
        AssertionUtils.must(!contract.isNew() || (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()), "价格条款必填");

        materialPurchaseContractRepository.save(contract);
        purchaseManager.generateContractFileIfPossible(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");
        AssertionUtils.must(!materialPurchaseShipmentRepository.existsByContractId(contract.getId()), "合同关联的物料已出运，无法删除");

        purchaseManager.deleteContract(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto review(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        reviewManager.startReview(contract);
        //        purchaseManager.submitContract(contract);

        contract.setStatus(MaterialPurchaseContractStatus.REVIEW);
        materialPurchaseContractRepository.save(contract);

        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto revoke(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        purchaseManager.revokeContract(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto saveClause(Long contractId, MaterialPurchaseContractUpdateClauseCommand command) {
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可修改条款");

        var clause = Optional.ofNullable(command.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(StringUtils.firstNonBlank(command.getClauseContent(), clause != null ? clause.getContent() : ""));
        materialPurchaseContractRepository.save(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto regenerateContract(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        purchaseManager.generateContractFileIfPossible(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = materialPurchaseContractRepository.require(contractId);
        purchaseManager.bindSchedulesToContract(contract, scheduleIds);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto removeItem(Long contractId, Long purchaseId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedule = materialPurchaseScheduleRepository.require(purchaseId);
        purchaseManager.removeScheduleFromContract(contract, purchaseSchedule);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractFeeDto saveContractFee(Long contractId, MaterialPurchaseContractFeeDto dto) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var fee = contract.getFees().stream()
            .filter(f -> f.hasTheSameId(dto.getId()))
            .findFirst()
            .orElseGet(MaterialPurchaseContractFee::new);

        fee.setFeeType(dto.getFeeType());
        fee.setAmount(dto.getAmount());
        fee.setRemark(dto.getRemark());
        if (fee.isNew()) {
            contract.addFee(fee);
        }

        materialPurchaseContractRepository.save(contract);

        purchaseManager.generateContractFileIfPossible(contract);
        return contractFeeConverter.toDto(fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteContractFee(Long contractId, Long feeId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var fee = contract.getFees().stream()
            .filter(f -> f.hasTheSameId(feeId))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("费用不存在"));
        AssertionUtils.must(!Boolean.TRUE.equals(fee.getIsSettled()), "已结算的附加费用不能删除");
        contract.removeFee(feeId);
        materialPurchaseContractRepository.save(contract);
        purchaseManager.generateContractFileIfPossible(contract);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseFeeDto> listMaterialPurchaseFees(Long bulkOrderId) {
        if (bulkOrderId == null) {
            return List.of();
        }
        return materialPurchaseFeeRepository.findByBulkOrder_IdOrderByIdDesc(bulkOrderId)
            .stream()
            .map(materialPurchaseFeeConverter::toDto)
            .toList();
    }

}

