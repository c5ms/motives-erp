package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.converter.PurchaseOrderConverter;
import com.motiveschina.erp.application.converter.PurchaseOrderFeeConverter;
import com.motiveschina.erp.application.converter.PurchaseScheduleConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ReviewManager;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.application.model.command.CreateScheduleFromRequestCommand;
import com.motiveschina.erp.application.model.command.PurchaseOrderUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.AvailableMaterialRequestQuery;
import com.motiveschina.erp.application.model.query.AvailableScheduleQuery;
import com.motiveschina.erp.application.model.query.PurchaseOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.purchase.order.*;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestStatus;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final ClauseRepository clauseRepository;
    private final PurchaseOrderRepository materialPurchaseContractRepository;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final StockRepository stockRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final PurchaseOrderEntryRepository materialPurchaseContractEntryRepository;
    private final MaterialExportRepository materialExportRepository;
    private final MaterialRequestRepository materialRequestRepository;

    private final PurchaseManager purchaseManager;

    private final PurchaseOrderFeeConverter purchaseOrderFeeConverter;
    private final PurchaseScheduleConverter materialPurchaseScheduleConverter;
    private final PurchaseOrderConverter purchaseOrderConverter;
    private final MaterialRequestConverter materialRequestConverter;
    private final PurchaseScheduleService purchaseScheduleService;
    private final ReviewManager reviewManager;

    @Transactional(readOnly = true)
    public Page<PurchaseOrderDto> query(PurchaseOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchaseOrder.class)
            .and(Objects.nonNull(query.getSupplierId()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.supplier).get(AbstractDomainRoot.Fields.id), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getMaterialCategory()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.materialCategory), query.getMaterialCategory()))
            .and(Objects.nonNull(query.getIsCustomerSpecified()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.isCustomerSpecified), query.getIsCustomerSpecified()))
            .and(Objects.nonNull(query.getPurpose()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.purpose), query.getPurpose()))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, builder) -> builder.like(root.get(PurchaseOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(purchaseOrderConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseOrderDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(PurchaseOrder.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(PurchaseOrder.Fields.no), "%" + keyword + "%")
            )).getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(purchaseOrderConverter::toQueryResult);
    }


    @Transactional(readOnly = true)
    public List<PurchaseScheduleDto> listSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedules = materialPurchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());
        return purchaseSchedules.stream().map(materialPurchaseScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderEntryDto> listEntries(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var entries = materialPurchaseContractEntryRepository.findByPurchaseOrder_Id(contract.getId());
        return entries.stream().map(purchaseOrderConverter::toEntryDto).toList();
    }

    @Transactional(readOnly = true)
    public Page<AvailableScheduleDto> queryAvailableSchedulesForShipment(AvailableScheduleQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchaseSchedule.class)
            .and((root, q, builder) -> builder.equal(root.get(PurchaseSchedule.Fields.status), PurchaseScheduleStatus.CONTRACT_EFFECTIVE))
            .and(StringUtils.isNotBlank(query.getContractNo()), (root, q, builder) -> builder.like(root.get(PurchaseSchedule.Fields.purchaseOrder).get(PurchaseOrder.Fields.no).as(String.class), "%" + query.getContractNo() + "%"))
            .and(StringUtils.isNotBlank(query.getMaterialName()), (root, q, builder) -> builder.like(root.get(PurchaseSchedule.Fields.material).get("invoiceName"), "%" + query.getMaterialName() + "%"))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, builder) -> builder.equal(root.get(PurchaseSchedule.Fields.supplier).get(AbstractDomainRoot.Fields.id), query.getSupplierId()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, builder) -> builder.like(root.get(PurchaseSchedule.Fields.bulkOrder).get("no").as(String.class), "%" + query.getBulkOrderNo() + "%"))
            .and((root, q, builder) -> builder.isNotNull(root.get(PurchaseSchedule.Fields.request).get(MaterialRequest.Fields.factory)))
            .getSpec();
        return materialPurchaseScheduleRepository.findAll(spec, pageable).map(materialPurchaseScheduleConverter::toAvailableScheduleDto);
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseOrderDto> getById(Long id) {
        return materialPurchaseContractRepository.findById(id).map(purchaseOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markEntryCompleted(Long entryId, Boolean completed) {
        var entry = materialPurchaseContractEntryRepository.require(entryId);
        entry.setIsCompleted(completed);
        materialPurchaseContractEntryRepository.save(entry);
        purchaseOrderConverter.toEntryDto(entry);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseOrderDto> listAvailableForReceipt(String keyword, Pageable pageable) {
        var spec = Specifications.query(PurchaseOrder.class)
            .and((root, q, builder) -> builder.equal(root.get(PurchaseOrder.Fields.status), PurchaseOrderStatus.EFFECTIVE))
            .and(StringUtils.isNotBlank(keyword), (root, q, builder) -> builder.or(
                builder.like(root.get(PurchaseOrder.Fields.no), "%" + keyword + "%"),
                builder.like(root.get(PurchaseOrder.Fields.supplier).get("shortName"), "%" + keyword + "%")
            ))
            .getSpec();
        return materialPurchaseContractRepository.findAll(spec, pageable).map(purchaseOrderConverter::toQueryResult);
    }


    @Transactional(readOnly = true)
    public List<PurchaseOrderFeeDto> listContractFees(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        return contract.getFees().stream().map(purchaseOrderFeeConverter::toDto).toList();
    }


    @Transactional(readOnly = true)
    public List<PurchaseScheduleDto> queryAvailableSchedules(Long contractId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var filteredSchedules = materialPurchaseScheduleRepository.findBySupplierIdAndPurchaseOrderIsNull(contract.getSupplier().getId());
        var matchedSchedules = filteredSchedules.stream().filter(contract::isMatch);

        var currentUser = ServiceUtils.getCurrentUser();
        if (currentUser.hasPurchasePositionRestriction()) {
            var userPositionIds = currentUser.getPurchasePositions();
            if (userPositionIds == null || userPositionIds.isEmpty()) {
                matchedSchedules = matchedSchedules.filter(s -> s.getPurchasePosition() == null);
            } else {
                matchedSchedules = matchedSchedules.filter(s ->
                    s.getPurchasePosition() == null || userPositionIds.contains(s.getPurchasePosition().getId())
                );
            }
        }

        return matchedSchedules.map(materialPurchaseScheduleConverter::toDto).toList();
    }


    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto save(PurchaseOrderDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(materialPurchaseContractRepository::require)
            .orElseGet(PurchaseOrder::new);

        var clause = Optional.ofNullable(dto.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(StringUtils.firstNonBlank(dto.getClauseContent(), null != clause ? clause.getContent() : ""));
        contract.setSigningPlace(dto.getSigningPlace());
        contract.setSigningDate(dto.getSigningDate());
        contract.setPaymentMethod(dto.getPaymentMethod());
        contract.setCurrency(dto.getCurrency());
        // 1. 根据币种设置税率默认值（新增时）
        if (contract.isNew() && dto.getTaxRate() == null) {
            if (Money.isRmb(dto.getCurrency())) {
                contract.setTaxRate(BigDecimal.valueOf(13));
            } else {
                contract.setTaxRate(BigDecimal.ZERO);
            }
        } else {
            contract.setTaxRate(dto.getTaxRate());
        }
        // 2. 校验币种+税率匹配
        contract.validateTaxRate();
        contract.setMaterialCategory(dto.getMaterialCategory());
        contract.setIsCustomerSpecified(dto.getIsCustomerSpecified());
        contract.setPurpose(dto.getPurpose());
        contract.setPaymentTerm(dto.getPaymentTerm());
        contract.setIncoterms(dto.getIncoterms());
        contract.setLightSource(dto.getLightSource());
        contract.setRequiresAdvancePayment(dto.getRequiresAdvancePayment());
        contract.setCompany(companyRepository.require(dto.getCompanyId()));

        if (contract.isNew()) {
            AssertionUtils.must(dto.getSupplierId() != null, "供应商ID不能为空");
            var supplier = supplierRepository.require(dto.getSupplierId());
            contract.setSupplier(supplier);
            // 规则：预付比例由供应商配置自动带出，页面不可编辑
            contract.setRequiresAdvancePayment(supplier.getRequiresAdvancePayment());
            contract.setAdvancePaymentRatio(supplier.getAdvancePaymentRatio());
            contract.setCustomer(customerRepository.require(dto.getCustomerId()));
            contract.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_CONTRACT));
        }
        // 规则：预付比例暂不支持修改，保留数据库现有值

        AssertionUtils.must(!contract.isNew() || dto.getPurpose() != null, "采购目的必填");
        AssertionUtils.must(!contract.isNew() || (dto.getPaymentTerm() != null && !dto.getPaymentTerm().isBlank()), "合同账期必填");
        AssertionUtils.must(!contract.isNew() || (dto.getIncoterms() != null && !dto.getIncoterms().isBlank()), "价格条款必填");

        materialPurchaseContractRepository.save(contract);
        purchaseManager.generateContractIfPossible(contract);
        return purchaseOrderConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = materialPurchaseContractRepository.require(id);

        // 1. 校验合同状态是否允许删除
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");

        // 2. 校验合同是否已有出运
        AssertionUtils.must(!materialExportRepository.existsByPurchaseOrder_Id(contract.getId()), "合同关联的物料已出运，无法删除");

        // 3. 校验合同是否已产生收料
        AssertionUtils.must(!materialBatchRepository.existsByPurchaseOrderEntry_PurchaseOrder_Id(contract.getId()), "合同下存在收料记录，无法删除");

        // 4. 校验采购计划是否已有下游数据
        var schedules = materialPurchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());
        for (var schedule : schedules) {
            AssertionUtils.must(!stockRepository.existsByPurchaseSchedule_Id(schedule.getId()), "采购计划已生成库存记录，无法删除");
            AssertionUtils.must(!materialBatchRepository.existsByPurchaseSchedule_Id(schedule.getId()), "采购计划已关联收料批次，无法删除");
            AssertionUtils.must(!materialExportRepository.existsByPurchaseScheduleId(schedule.getId()), "采购计划已关联出运记录，无法删除");
        }

        purchaseManager.deleteContract(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto review(Long id) {
        var order = materialPurchaseContractRepository.require(id);
        reviewManager.startReview(order);
        return purchaseOrderConverter.toDto(order);
    }

    /**
     * 撤销/撤回
     * 职责：委托给审批管理器处理
     */
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto revoke(Long id) {
        var order = materialPurchaseContractRepository.require(id);
//        reviewManager.revokeReview(order);
        purchaseManager.revokeOrder( order);
        return purchaseOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto saveClause(Long contractId, PurchaseOrderUpdateClauseCommand command) {
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可修改条款");

        var clause = Optional.ofNullable(command.getClauseId()).map(clauseRepository::require).orElse(null);
        contract.setClause(clause);
        contract.setClauseContent(StringUtils.firstNonBlank(command.getClauseContent(), clause != null ? clause.getContent() : ""));
        materialPurchaseContractRepository.save(contract);
        return purchaseOrderConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto regenerateContract(Long id) {
        var contract = materialPurchaseContractRepository.require(id);
        purchaseManager.generateContractIfPossible(contract);
        return purchaseOrderConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto addItemsFromSchedules(Long contractId, List<Long> scheduleIds) {
        var contract = materialPurchaseContractRepository.require(contractId);
        purchaseManager.bindSchedulesToContract(contract, scheduleIds);
        return purchaseOrderConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto removeItem(Long contractId, Long purchaseId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var purchaseSchedule = materialPurchaseScheduleRepository.require(purchaseId);
        // 1. 物理删除采购计划，同步物料需求
        purchaseManager.deleteSchedule(purchaseSchedule);
        // 2. 重算合同明细
        var remainingSchedules = materialPurchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());
        contract.bindSchedules(remainingSchedules);
        materialPurchaseContractEntryRepository.saveAll(contract.getEntries());
        materialPurchaseContractRepository.saveAndFlush(contract);
        // 3. 尝试生成合同
        purchaseManager.generateContractIfPossible(contract);
        return purchaseOrderConverter.toDto(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrderFeeDto saveContractFee(Long contractId, PurchaseOrderFeeDto dto) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var fee = contract.getFees().stream()
            .filter(f -> f.hasTheSameId(dto.getId()))
            .findFirst()
            .orElseGet(PurchaseOrderFee::new);

        fee.setFeeType(dto.getFeeType());
        fee.setAmount(dto.getAmount());
        fee.setRemark(dto.getRemark());
        if (fee.isNew()) {
            contract.addFee(fee);
        }

        materialPurchaseContractRepository.save(contract);

        purchaseManager.generateContractIfPossible(contract);
        return purchaseOrderFeeConverter.toDto(fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteContractFee(Long contractId, Long feeId) {
        var contract = materialPurchaseContractRepository.require(contractId);
        var fee = contract.getFees().stream()
            .filter(f -> f.hasTheSameId(feeId))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("费用不存在"));
        contract.removeFee(feeId);
        materialPurchaseContractRepository.save(contract);
        purchaseManager.generateContractIfPossible(contract);
    }

    @Transactional(readOnly = true)
    public List<MaterialRequestDto> queryAvailableMaterialRequests(Long contractId, AvailableMaterialRequestQuery query) {
        // 1. 获取合同并校验
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(contract.getSupplier() != null, "合同供应商不能为空");
        AssertionUtils.must(contract.getCustomer() != null, "合同客户不能为空");

        // 2. 获取当前用户权限
        var currentUser = ServiceUtils.getCurrentUser();
        var purchasePositions = currentUser.getPurchasePositions();

        // 3. 构建查询条件
        var spec = Specifications.query(MaterialRequest.class)
            // 固定条件：供应商、客户、状态
            .and((root, q, b) -> b.equal(root.get(MaterialRequest.Fields.supplier).get("id"), contract.getSupplier().getId()))
            .and((root, q, b) -> b.equal(root.get(MaterialRequest.Fields.customer).get("id"), contract.getCustomer().getId()))
            .and((root, q, b) -> b.equal(root.get(MaterialRequest.Fields.status), MaterialRequestStatus.EFFECTIVE))
            // 合同可选条件：物料类型、客户指定
            .and(contract.getMaterialCategory() != null, (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.material).get("category"), contract.getMaterialCategory()))
            .and(contract.getIsCustomerSpecified() != null, (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.isCustomerSpecified), contract.getIsCustomerSpecified()))
            // 用户筛选条件：是否包含已采购
            .and(!Boolean.TRUE.equals(query.getIncludePurchased()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.isPurchased), false))
            // 用户筛选条件：客户订单号(模糊搜索)
            .and(StringUtils.isNotBlank(query.getPo()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.bulkOrder).get("po"), "%" + query.getPo() + "%"))
            // 用户筛选条件：客户子单号(模糊搜索)
            .and(StringUtils.isNotBlank(query.getPoItem()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.bulkOrder).get("poItem"), "%" + query.getPoItem() + "%"))
            // 用户筛选条件：款式ID
            .and(query.getStyleId() != null, (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.style).get("id"), query.getStyleId()))
            // 用户筛选条件：工厂ID
            .and(query.getFactoryId() != null, (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.factory).get("id"), query.getFactoryId()))
            // 权限限制：采购组
            .and(currentUser.hasPurchasePositionRestriction(), (root, q, b) -> {
                if (purchasePositions == null || purchasePositions.isEmpty()) {
                    return b.isNull(root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition"));
                }
                return b.or(
                    b.isNull(root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition")),
                    root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition").get("id").in(purchasePositions)
                );
            })
            .getSpec();

        // 4. 执行查询并转换
        return materialRequestRepository.findAll(spec).stream()
            .map(materialRequestConverter::toDto)
            .toList();
    }

@Transactional(rollbackFor = Exception.class)
    public PurchaseOrderDto createSchedulesFromRequests(Long contractId, List<CreateScheduleFromRequestCommand> commands) {
        var contract = materialPurchaseContractRepository.require(contractId);
        AssertionUtils.must(!commands.isEmpty(), "创建命令列表不能为空");

        List<Long> scheduleIds = new ArrayList<>();

        for (CreateScheduleFromRequestCommand command : commands) {
            var request = materialRequestRepository.require(command.getRequestId());
            PurchaseScheduleDto scheduleDto = new PurchaseScheduleDto();
            scheduleDto.setMaterialId(request.getMaterial().getId());
            scheduleDto.setMaterialPriceId(command.getMaterialPriceId());
            scheduleDto.setPurchaseQuantity(command.getPurchaseQuantity());
            scheduleDto.setRemark(command.getRemark());

            PurchaseScheduleDto created = purchaseScheduleService.save(command.getRequestId(), scheduleDto);
            scheduleIds.add(created.getId());
        }

        purchaseManager.bindSchedulesToContract(contract, scheduleIds);

        return purchaseOrderConverter.toDto(contract);
}

}

