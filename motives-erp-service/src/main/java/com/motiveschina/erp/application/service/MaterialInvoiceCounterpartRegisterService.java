package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialInvoiceCounterpartRegisterConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.FinancialManager;
import com.motiveschina.erp.application.model.command.MaterialInvoiceCounterpartRegisterCommand;
import com.motiveschina.erp.application.model.dto.AvailableShipmentDto;
import com.motiveschina.erp.application.model.dto.MaterialInvoiceCounterpartRegisterDto;
import com.motiveschina.erp.application.model.query.AvailableShipmentQuery;
import com.motiveschina.erp.application.model.query.MaterialInvoiceCounterpartRegisterQuery;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.MaterialInvoiceCounterpartRegister;
import com.motiveschina.erp.domain.financial.MaterialInvoiceCounterpartRegisterItem;
import com.motiveschina.erp.domain.financial.MaterialInvoiceCounterpartRegisterRepository;
import com.motiveschina.erp.domain.financial.MaterialInvoiceCounterpartRegisterStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialInvoiceCounterpartRegisterService {

    private final MaterialInvoiceCounterpartRegisterRepository repository;
    private final MaterialInvoiceCounterpartRegisterConverter converter;
    private final CompanyRepository companyRepository;
    private final FactoryRepository factoryRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkMaterialCostRepository bulkMaterialCostRepository;
    private final FinancialManager financialManager;

    @Transactional(readOnly = true)
    public Page<MaterialInvoiceCounterpartRegisterDto> query(MaterialInvoiceCounterpartRegisterQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialInvoiceCounterpartRegister.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(MaterialInvoiceCounterpartRegister.Fields.no).as(String.class), "%" + query.getNo().trim() + "%"))
            .and(query.getCompanyId() != null, (root, q, b) -> b.equal(root.get(MaterialInvoiceCounterpartRegister.Fields.company).get("id"), query.getCompanyId()))
            .and(query.getPaymentFactoryId() != null, (root, q, b) -> b.equal(root.get(MaterialInvoiceCounterpartRegister.Fields.paymentFactory).get("id"), query.getPaymentFactoryId()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(MaterialInvoiceCounterpartRegister.Fields.status), query.getStatus()))
            .and(query.getRegisterDateStart() != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get(MaterialInvoiceCounterpartRegister.Fields.registerDate), query.getRegisterDateStart()))
            .and(query.getRegisterDateEnd() != null, (root, q, b) -> b.lessThanOrEqualTo(root.get(MaterialInvoiceCounterpartRegister.Fields.registerDate), query.getRegisterDateEnd()))
            .and(StringUtils.isNotBlank(query.getValidationStatus()), (root, q, b) -> b.equal(root.get(MaterialInvoiceCounterpartRegister.Fields.validationStatus), query.getValidationStatus()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialInvoiceCounterpartRegisterDto> getById(Long id) {
        return repository.findById(id).map(converter::toEnrichedDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialInvoiceCounterpartRegisterDto save(MaterialInvoiceCounterpartRegisterCommand cmd) {
        AssertionUtils.must(cmd.getCompanyId() != null, "往来账户不能为空");
        AssertionUtils.must(cmd.getPaymentFactoryId() != null, "收款工厂不能为空");
        
        var entity = Optional.ofNullable(cmd.getId())
            .map(id -> repository.require(id, "对开登记单不存在"))
            .orElseGet(MaterialInvoiceCounterpartRegister::new);
        
        AssertionUtils.must(entity.canEdit(), "已提交数据不允许修改");
        
        entity.setCompany(companyRepository.require(cmd.getCompanyId()));
        entity.setPaymentFactory(factoryRepository.require(cmd.getPaymentFactoryId()));
        entity.setMaterialInvoiceAmount(cmd.getMaterialInvoiceAmount());
        entity.setProcessingInvoiceAmount(cmd.getProcessingInvoiceAmount());
        entity.setGarmentInvoiceAmount(cmd.getGarmentInvoiceAmount());
        entity.setRemark(cmd.getRemark());
        entity.setRegisterDate(cmd.getRegisterDate() != null ? cmd.getRegisterDate() : LocalDate.now());
        entity.setRegistrant(ServiceUtils.getCurrentUser().getName());
        
        if (cmd.getGarmentInvoiceIds() != null) {
            entity.setGarmentInvoiceIds(cmd.getGarmentInvoiceIds().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (cmd.getBulkShipmentIds() != null) {
            entity.setBulkShipmentIds(cmd.getBulkShipmentIds().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        
        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_INVOICE_COUNTERPART_REGISTER));
            entity.setStatus(MaterialInvoiceCounterpartRegisterStatus.DRAFT);
        }
        
        entity.calculateDifference();
        
        if (cmd.getItems() != null && !cmd.getItems().isEmpty()) {
            entity.getItems().clear();
            for (var itemCmd : cmd.getItems()) {
                var item = new MaterialInvoiceCounterpartRegisterItem();
                item.setRegister(entity);
                if (itemCmd.getMaterialCostId() != null) {
                    item.setMaterialCost(bulkMaterialCostRepository.findById(itemCmd.getMaterialCostId()).orElse(null));
                }
                item.setCounterpartAmount(itemCmd.getCounterpartAmount());
                item.setRemark(itemCmd.getRemark());
                entity.addItem(item);
            }
        }
        
        repository.save(entity);
        return converter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialInvoiceCounterpartRegisterDto submit(Long id) {
        var entity = repository.require(id, "对开登记单不存在");
        AssertionUtils.must(entity.getStatus() == MaterialInvoiceCounterpartRegisterStatus.DRAFT, "只有草稿可提交");
        AssertionUtils.must(entity.getBulkShipmentIds() != null && !entity.getBulkShipmentIds().isEmpty(), "请先关联走货数据");
        AssertionUtils.must(entity.getItems() != null && !entity.getItems().isEmpty(), "请先添加物料成本明细");
        AssertionUtils.must(entity.getMaterialInvoiceAmount() != null && entity.getMaterialInvoiceAmount().compareTo(java.math.BigDecimal.ZERO) > 0, "物料发票金额不能为空");
        AssertionUtils.must(entity.getProcessingInvoiceAmount() != null && entity.getProcessingInvoiceAmount().compareTo(java.math.BigDecimal.ZERO) >= 0, "加工费发票金额不能为空");
        AssertionUtils.must(entity.getGarmentInvoiceAmount() != null && entity.getGarmentInvoiceAmount().compareTo(java.math.BigDecimal.ZERO) > 0, "成衣发票金额不能为空");
        
        entity.calculateDifference();
        AssertionUtils.must("BALANCED".equals(entity.getValidationStatus()), "发票金额不匹配，请先校验");
        
        entity.submit();
        repository.save(entity);
        
        for (var item : entity.getItems()) {
            if (item.getMaterialCost() != null && item.getMaterialCost().getReceiptItem() != null) {
                financialManager.syncInvoiceInfoFromMatch(
                    item.getMaterialCost().getReceiptItem().getId(),
                    entity.getGarmentInvoiceIds(),
                    item.getCounterpartAmount()
                );
            }
        }
        
        return converter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialInvoiceCounterpartRegisterDto revoke(Long id) {
        var entity = repository.require(id, "对开登记单不存在");
        AssertionUtils.must(entity.getStatus() == MaterialInvoiceCounterpartRegisterStatus.EFFECTIVE, "只有生效可撤销");
        
        for (var item : entity.getItems()) {
            if (item.getMaterialCost() != null && item.getMaterialCost().getReceiptItem() != null) {
                financialManager.clearInvoiceInfo(item.getMaterialCost().getReceiptItem().getId());
            }
        }
        
        entity.revoke();
        repository.save(entity);
        return converter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;
        var entity = repository.findById(id).orElse(null);
        if (entity == null) return;
        AssertionUtils.must(entity.canDelete(), "已提交数据不允许删除");
        repository.delete(entity);
    }

    @Transactional(readOnly = true)
    public List<AvailableShipmentDto> listAvailableShipments(AvailableShipmentQuery query) {
        AssertionUtils.must(query.getCompanyId() != null, "往来账户不能为空");
        
        var spec = Specifications.query(BulkShipment.class)
            .and((root, q, b) -> b.equal(root.get("settlementCompany").get("id"), query.getCompanyId()))
            .and((root, q, b) -> b.equal(root.get("outboundFactory").get("isOversea"), false))
            .and((root, q, b) -> b.equal(root.get("isSettled"), true))
            .and((root, q, b) -> b.equal(root.get("isCost"), true))
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> b.like(root.get("invoiceNo"), "%" + query.getInvoiceNo().trim() + "%"))
            .and(query.getOutboundFactoryId() != null, (root, q, b) -> b.equal(root.get("outboundFactory").get("id"), query.getOutboundFactoryId()))
            .and(query.getCustomerId() != null, (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null, (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(query.getShipDateStart() != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get("shipDate"), query.getShipDateStart()))
            .and(query.getShipDateEnd() != null, (root, q, b) -> b.lessThanOrEqualTo(root.get("shipDate"), query.getShipDateEnd()))
            .getSpec();
        
        return bulkShipmentRepository.findAll(spec).stream()
            .map(converter::toAvailableShipmentDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MaterialInvoiceCounterpartRegisterDto validate(Long id) {
        var entity = repository.require(id, "对开登记单不存在");
        entity.calculateDifference();
        return converter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialInvoiceCounterpartRegisterDto saveBulkShipmentIds(Long id, List<Long> bulkShipmentIds) {
        var entity = repository.require(id, "对开登记单不存在");
        AssertionUtils.must(entity.canEdit(), "已提交数据不允许修改");
        entity.setBulkShipmentIds(bulkShipmentIds != null ? bulkShipmentIds.stream().filter(Objects::nonNull).collect(Collectors.toList()) : List.of());
        
        var materialCosts = bulkMaterialCostRepository.findByBulkShipmentIdIn(bulkShipmentIds);
        var materialCostIds = materialCosts.stream()
            .filter(mc -> mc.getFactory() != null && !Boolean.TRUE.equals(mc.getFactory().getIsOversea()))
            .map(BulkMaterialCost::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        entity.setBulkMaterialCostIds(materialCostIds);
        
        entity.getItems().clear();
        for (var mc : materialCosts) {
            if (mc.getFactory() == null || Boolean.TRUE.equals(mc.getFactory().getIsOversea())) continue;
            var item = new MaterialInvoiceCounterpartRegisterItem();
            item.setRegister(entity);
            item.setMaterialCost(mc);
            item.setCounterpartAmount(mc.getConsumeAmount());
            entity.addItem(item);
        }
        
        repository.save(entity);
        return converter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialInvoiceCounterpartRegisterDto saveGarmentInvoiceIds(Long id, List<Long> garmentInvoiceIds) {
        var entity = repository.require(id, "对开登记单不存在");
        AssertionUtils.must(entity.canEdit(), "已提交数据不允许修改");
        entity.setGarmentInvoiceIds(garmentInvoiceIds != null ? garmentInvoiceIds.stream().filter(Objects::nonNull).collect(Collectors.toList()) : List.of());
        repository.save(entity);
        return converter.toEnrichedDto(entity);
    }
}