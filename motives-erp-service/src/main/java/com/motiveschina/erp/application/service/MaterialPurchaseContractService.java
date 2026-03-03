package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseContractConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseScheduleConverter;
import com.motiveschina.erp.application.model.command.MaterialPurchaseContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiverDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseContractQuery;
import com.motiveschina.erp.application.permission.MaterialPurchaseContractActionChecker;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.purchase.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.clause.ClauseRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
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

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final ClauseRepository clauseRepository;
    private final SettlementManager settlementManager;
    private final ApprovalManager approvalManager;
    private final PurchaseManager purchaseManager;
    private final MaterialPurchaseScheduleConverter materialPurchaseScheduleConverter;
    private final MaterialPurchaseContractConverter materialPurchaseContractConverter;
    private final MaterialPurchaseContractActionChecker contractAuthorizer;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> query(MaterialPurchaseContractQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseContract.class)
            .and(Objects.nonNull(query.getSupplierId()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.supplier).get(AbstractDomainRoot.Fields.id), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getMaterialCategory()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.materialCategory), query.getMaterialCategory()))
            .and(Objects.nonNull(query.getMaterialSource()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.materialSource), query.getMaterialSource()))
            .and(Objects.nonNull(query.getPurpose()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.purpose), query.getPurpose()))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getSettlementStatus()), (root, q, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.settlementStatus), query.getSettlementStatus()))
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, builder) -> builder.like(root.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(contract -> {
            var dto = materialPurchaseContractConverter.toQueryResult(contract);
            dto.setPermission(contractAuthorizer.authorize(contract));
            return dto;
        });
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseContract.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(MaterialPurchaseContract.Fields.no), "%" + keyword + "%")
            )).getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(materialPurchaseContractConverter::toQueryResult);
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
        contract.setPaymentMethod(dto.getPaymentMethod());
        contract.setTaxRate(dto.getTaxRate());
        contract.setCurrency(dto.getCurrency());
        contract.setMaterialCategory(dto.getMaterialCategory());
        contract.setMaterialSource(dto.getMaterialSource());
        contract.setPurpose(dto.getPurpose());
        contract.setPaymentTerm(dto.getPaymentTerm());
        contract.setIncoterms(dto.getIncoterms());
        contract.setLightSource(dto.getLightSource());
        contract.setTaxRate(Optional.ofNullable(dto.getTaxRate()).orElse(BigDecimal.valueOf(13)));
        contract.setCompany(companyRepository.require(dto.getCompanyId()));

        if (contract.isNew()) {
            AssertionUtils.must(dto.getSupplierId() != null, "供应商ID不能为空");
            contract.setSupplier(supplierRepository.require(dto.getSupplierId()));
            contract.setCustomer(customerRepository.require(dto.getCustomerId()));
            contract.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_CONTRACT));
        }

        AssertionUtils.must(!contract.isNew() || dto.getPurpose() != null, "采购目的必填");
        AssertionUtils.must(!contract.isNew() || (dto.getPaymentTerm() != null && !dto.getPaymentTerm().isBlank()), "合同账期必填");
        AssertionUtils.must(!contract.isNew() || (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()), "价格条款必填");

        purchaseManager.saveContract(contract);

        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");
        purchaseManager.deleteContract(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto review(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        // 合同生效
        purchaseManager.submitContract(contract);
        //生成结算单
        settlementManager.generatePurchaseSettlement(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto revoke(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        purchaseManager.revokeContract(contract);
        settlementManager.invalidatePurchaseSettlement(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto saveClause(Long contractId, MaterialPurchaseContractUpdateClauseCommand command) throws Exception {
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可修改条款");

        var clause = Optional.ofNullable(command.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(StringUtils.firstNonBlank(command.getClauseContent(), clause != null ? clause.getContent() : ""));
        purchaseManager.saveContract(contract);

        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto regenerateContract(Long id) throws Exception {
        var contract = materialPurchaseContractRepository.require(id);
        purchaseManager.generateContractFileIfPossible(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> queryAvailableSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var filteredSchedules = materialPurchaseScheduleRepository.findBySupplierIdAndContractIsNull(contract.getSupplier().getId());
        return filteredSchedules.stream().filter(contract::isMatch).map(materialPurchaseScheduleConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var schedules = materialPurchaseScheduleRepository.findAllById(scheduleIds)
            .stream()
            .filter(contract::isMatch)
            .toList();
        contract.signup(schedules);
        materialPurchaseScheduleRepository.saveAll(schedules);

        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(allPurchaseSchedules);

        materialPurchaseContractRepository.save(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto removeItem(Long contractId, Long purchaseId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedule = materialPurchaseScheduleRepository.require(purchaseId);
        AssertionUtils.must(null == purchaseSchedule.getContract() || !Objects.equals(purchaseSchedule.getContract().getId(), contractId), "采购计划不属于该合同");
        purchaseManager.removeSchedule(contract, purchaseSchedule);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseFeeDto saveItemFee(Long contractId, MaterialPurchaseFeeDto dto) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedule = materialPurchaseScheduleRepository.require(dto.getPurchaseId());
        AssertionUtils.must(Objects.equals(purchaseSchedule.getContract().getId(), contractId), "采购计划不属于该合同");

        var purchaseFee = Optional.ofNullable(dto.getId())
            .flatMap(id -> purchaseSchedule.getPurchaseFees().stream().filter(f -> Objects.equals(f.getId(), id)).findFirst())
            .orElseGet(() -> {
                var newFee = new MaterialPurchaseFee();
                newFee.setPurchaseSchedule(purchaseSchedule);
                newFee.setBulkOrderId(purchaseSchedule.getBulkOrderId());
                purchaseSchedule.getPurchaseFees().add(newFee);
                return newFee;
            });

        purchaseFee.setFeeType(dto.getFeeType());
        purchaseFee.setAmount(dto.getAmount());
        purchaseFee.setRemark(dto.getRemark());

        purchaseSchedule.tidy();
        materialPurchaseScheduleRepository.save(purchaseSchedule);

        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(purchaseSchedules);
        materialPurchaseContractRepository.save(contract);
        return materialPurchaseContractConverter.toDto(purchaseFee);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItemFee(Long contractId, Long purchaseId, Long feeId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedule = materialPurchaseScheduleRepository.require(purchaseId);
        AssertionUtils.must(Objects.equals(purchaseSchedule.getContract().getId(), contractId), "采购计划不属于该合同");
        purchaseManager.removeFee(contract, purchaseSchedule, feeId);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> listSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        return purchaseSchedules.stream().map(materialPurchaseScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseFeeDto> listItemFees(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        return purchaseSchedules.stream()
            .flatMap(purchaseSchedule -> purchaseSchedule.getPurchaseFees() != null ? purchaseSchedule.getPurchaseFees().stream() : java.util.stream.Stream.empty())
            .map(materialPurchaseContractConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto saveReceivers(Long contractId, List<MaterialPurchaseReceiverDto> dtos) {
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT || contract.getStatus() == MaterialPurchaseContractStatus.REVOKED, "合同状态无效");

        var receivers = dtos != null ? dtos.stream()
            .map(dto -> {
                if (dto == null) {
                    return null;
                }
                var receiver = new MaterialPurchaseContractReceiver();
                receiver.setFactoryId(dto.getFactoryId());
                receiver.setContactName(dto.getContactName());
                receiver.setContactPhone(dto.getContactPhone());
                receiver.setAddress(dto.getAddress());
                receiver.setRemark(dto.getRemark());
                return receiver;
            })
            .filter(Objects::nonNull)
            .toList() : List.<MaterialPurchaseContractReceiver>of();
        contract.setReceivers(receivers);

        materialPurchaseContractRepository.save(contract);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseContractDto> getById(Long id) {
        return materialPurchaseContractRepository.findById(id).map(contract -> {
            var dto = materialPurchaseContractConverter.toDto(contract);
            dto.setPermission(contractAuthorizer.authorize(contract));
            return dto;
        });
    }

}

