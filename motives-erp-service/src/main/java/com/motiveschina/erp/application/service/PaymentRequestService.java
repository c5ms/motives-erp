package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialPurchaseSettlementConverter;
import com.motiveschina.erp.application.converter.PaymentRequestConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.query.PaymentRequestQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.payment.PaymentRequest;
import com.motiveschina.erp.domain.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.payment.PaymentRequestRepository;
import com.motiveschina.erp.domain.payment.PaymentRequestStatus;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentRequestService {

    private final PaymentRequestRepository paymentRequestRepository;
    private final MaterialPurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final CompanyRepository companyRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final PaymentRequestConverter converter;
    private final MaterialPurchaseSettlementConverter materialSettlementConverter;
    private final ProductionSettlementConverter productionSettlementConverter;

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto create(PaymentRequestBiz biz, Long companyId, Long payeeId, String currency, String paymentMethod) {
        var company = companyRepository.require(companyId);
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PAYMENT_REQUEST));
        paymentRequest.setBiz(biz);
        paymentRequest.setCompany(company);
        paymentRequest.setCurrency(currency);
        paymentRequest.setPaymentMethod(paymentMethod);
        paymentRequest.setStatus(PaymentRequestStatus.DRAFT);

        if (biz == PaymentRequestBiz.PURCHASE_SETTLEMENT) {
            var supplier = supplierRepository.require(payeeId);
            paymentRequest.setSupplier(supplier);
        } else if (biz == PaymentRequestBiz.PRODUCTION_SETTLEMENT) {
            var factory = factoryRepository.require(payeeId);
            paymentRequest.setFactory(factory);
        }

        paymentRequestRepository.save(paymentRequest);
        return converter.toDto(paymentRequest);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto save(PaymentRequestDto dto) {
        var paymentRequest = paymentRequestRepository.require(dto.getId());
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        paymentRequest.setCurrency(dto.getCurrency());
        paymentRequest.setPaymentMethod(dto.getPaymentMethod());
        paymentRequest.setRemark(dto.getRemark());
        paymentRequestRepository.save(paymentRequest);

        return getById(dto.getId()).orElse(null);
    }

    @Transactional(readOnly = true)
    public Optional<PaymentRequestDto> getById(Long id) {
        return paymentRequestRepository.findById(id)
            .map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<PaymentRequestDto> query(PaymentRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(PaymentRequest.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(PaymentRequest.Fields.no), query.getNo().toString()))
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(PaymentRequest.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getBiz()),
                (root, q, b) -> b.equal(root.get(PaymentRequest.Fields.biz), query.getBiz()))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(PaymentRequest.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getCompanyId()),
                (root, q, b) -> b.equal(root.get(PaymentRequest.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get(PaymentRequest.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getFactoryId()),
                (root, q, b) -> b.equal(root.get(PaymentRequest.Fields.factory).get("id"), query.getFactoryId()))
            .getSpec();
        return paymentRequestRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseSettlementDto> listAvailableMaterialSettlements(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE_SETTLEMENT, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getSupplier() != null, "收款方未设置");

        var settlements = materialSettlementRepository.findAvailableForPayment(paymentRequest.getSupplier().getId());
        return settlements.stream().map(materialSettlementConverter::toQueryResult).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionSettlementDto> listAvailableProductionSettlements(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION_SETTLEMENT, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getFactory() != null, "收款方未设置");

        var settlements = productionSettlementRepository.findAvailableForPayment(paymentRequest.getFactory().getId());
        return settlements.stream().map(productionSettlementConverter::toQueryResult).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addMaterialSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE_SETTLEMENT, "业务类型不正确");

        var settlement = materialSettlementRepository.require(settlementId);
        settlement.attachToPaymentRequest(paymentRequest);
        materialSettlementRepository.save(settlement);

        recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addProductionSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION_SETTLEMENT, "业务类型不正确");

        var settlement = productionSettlementRepository.require(settlementId);
        settlement.attachToPaymentRequest(paymentRequest);
        productionSettlementRepository.save(settlement);

        recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeMaterialSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var settlement = materialSettlementRepository.require(settlementId);
        settlement.detachFromPaymentRequest(paymentRequest);
        materialSettlementRepository.save(settlement);

        recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeProductionSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var settlement = productionSettlementRepository.require(settlementId);
        settlement.detachFromPaymentRequest(paymentRequest);
        productionSettlementRepository.save(settlement);

        recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto submit(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可提交");

        var hasSettlements = hasSettlements(paymentRequest);
        AssertionUtils.must(hasSettlements, "请添加结算单");

        paymentRequest.submit();
        paymentRequestRepository.save(paymentRequest);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto confirmPayment(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.getStatus() == PaymentRequestStatus.SUBMITTED, "只有已提交可确认付款");

        paymentRequest.confirmPayment();

        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(id);
        for (var settlement : materialSettlements) {
            settlement.markPaid(paymentRequest);
            materialSettlementRepository.save(settlement);
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(id);
        for (var settlement : productionSettlements) {
            settlement.markPaid(paymentRequest);
            productionSettlementRepository.save(settlement);
        }

        paymentRequestRepository.save(paymentRequest);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto revoke(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.getStatus() == PaymentRequestStatus.SUBMITTED, "只有已提交可撤销");

        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(id);
        for (var settlement : materialSettlements) {
            settlement.setPaymentRequest(null);
            materialSettlementRepository.save(settlement);
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(id);
        for (var settlement : productionSettlements) {
            settlement.setPaymentRequest(null);
            productionSettlementRepository.save(settlement);
        }

        paymentRequest.revoke();
        paymentRequest.setTotalAmount(BigDecimal.ZERO);
        paymentRequestRepository.save(paymentRequest);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.canDelete(), "只有草稿可删除");

        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(id);
        for (var settlement : materialSettlements) {
            settlement.setPaymentRequest(null);
            materialSettlementRepository.save(settlement);
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(id);
        for (var settlement : productionSettlements) {
            settlement.setPaymentRequest(null);
            productionSettlementRepository.save(settlement);
        }

        paymentRequestRepository.delete(paymentRequest);
    }

    private boolean hasSettlements(PaymentRequest paymentRequest) {
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        return CollUtil.isNotEmpty(materialSettlements) || CollUtil.isNotEmpty(productionSettlements);
    }

    private void recalculateTotalAmount(PaymentRequest paymentRequest) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            if (settlement.getTotalAmount() != null) {
                totalAmount = totalAmount.add(settlement.getTotalAmount());
            }
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            if (settlement.getTotalAmount() != null) {
                totalAmount = totalAmount.add(settlement.getTotalAmount());
            }
        }

        paymentRequest.setTotalAmount(totalAmount);
    }
}