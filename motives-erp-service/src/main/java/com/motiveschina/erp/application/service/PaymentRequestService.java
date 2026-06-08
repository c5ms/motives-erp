package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.PurchaseSampleApplicationConverter;
import com.motiveschina.erp.application.converter.LogisticsSettlementConverter;
import com.motiveschina.erp.application.converter.PurchaseSettlementConverter;
import com.motiveschina.erp.application.converter.PaymentRequestConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementConverter;
import com.motiveschina.erp.application.converter.LogisticsBillRequestConverter;
import com.motiveschina.erp.application.converter.TariffSettlementConverter;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDeptDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestAdvanceOffsetSaveItem;
import com.motiveschina.erp.application.model.dto.PaymentRequestContractAdvanceGroupDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.OtherFeeSimpleDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationSimpleDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementDto;
import com.motiveschina.erp.application.model.query.PaymentRequestQuery;
import com.motiveschina.erp.application.model.vo.PurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.manager.PaymentManager;
import com.motiveschina.erp.application.manager.ReviewManager;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDeptRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestRepository;
import java.util.List;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplication;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationRepository;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationStatus;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffset;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffsetRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffset;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffsetKind;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffsetRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlement;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.motiveschina.erp.framework.utils.AmountUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentRequestService {

    private static final BigDecimal ADVANCE_PAYMENT_RATIO_MULTIPLIER = new BigDecimal("100");
    /** payment_request_settlement_offset.offset_amount 落库与分摊计算保留小数位 */
    private static final int SETTLEMENT_OFFSET_AMOUNT_SCALE = 2;
    private static final int SETTLEMENT_OFFSET_DIVIDE_SCALE = DomainConstants.CALCULATION_SCALE;

    private final PaymentRequestRepository paymentRequestRepository;
    private final PaymentRequestAdvanceOffsetRepository advanceOffsetRepository;
    private final PaymentRequestSettlementOffsetRepository settlementOffsetRepository;
    private final PurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final LogisticsSettlementRepository logisticsSettlementRepository;
    private final TariffSettlementRepository tariffSettlementRepository;
    private final PurchaseOrderRepository materialPurchaseContractRepository;
    private final ProductionContractRepository productionContractRepository;
    private final CompanyRepository companyRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final ForwarderRepository forwarderRepository;
    private final CustomerRepository customerRepository;
    private final ThirdCompanyRepository thirdCompanyRepository;
    private final PaymentRequestConverter converter;
    private final PurchaseSettlementConverter materialSettlementConverter;
    private final ProductionSettlementConverter productionSettlementConverter;
    private final LogisticsSettlementConverter logisticsSettlementConverter;
    private final LogisticsBillRequestConverter logisticsBillRequestConverter;
    private final TariffSettlementConverter tariffSettlementConverter;
    private final LogisticsBillRequestRepository logisticsBillRequestRepository;
    private final LogisticsBillRequestDeptRepository logisticsBillRequestDeptRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final PurchaseSampleApplicationRepository sampleApplicationRepository;
    private final PurchaseSampleApplicationConverter sampleApplicationConverter;
    private final PaymentManager paymentManager;
    private final ReviewManager reviewManager;
    private final DingDeptRepository dingDeptRepository;

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto create(PaymentRequestBiz biz, Long companyId, Long payeeId, String currency, String paymentMethod, PayeeType payeeType) {
        var company = companyRepository.require(companyId);
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PAYMENT_REQUEST));
        paymentRequest.setBiz(biz);
        paymentRequest.setCompany(company);
        paymentRequest.setCurrency(currency);
        paymentRequest.setPaymentMethod(paymentMethod);
        paymentRequest.setStatus(PaymentRequestStatus.DRAFT);

        // 1. 设置申请人信息
        CurrentUser currentUser = ServiceUtils.getCurrentUser();
        paymentRequest.setApplicantId(currentUser.getId());
        paymentRequest.setApplicantName(currentUser.getName());

        // 2. 设置申请部门信息
        if (currentUser.getDingDeptId() != null && currentUser.getDingDeptId() > 0) {
            dingDeptRepository.findByDeptId(currentUser.getDingDeptId())
                .ifPresent(dept -> {
                    paymentRequest.setApplicantDeptId(dept.getDeptId());
                    paymentRequest.setApplicantDeptName(dept.getName());
                });
        }

        if (biz == PaymentRequestBiz.PURCHASE) {
            var supplier = supplierRepository.require(payeeId);
            paymentRequest.setSupplier(supplier);
        } else if (biz == PaymentRequestBiz.PRODUCTION) {
            var factory = factoryRepository.require(payeeId);
            paymentRequest.setFactory(factory);
        } else if (biz == PaymentRequestBiz.PURCHASE_ADVANCE) {
            var supplier = supplierRepository.require(payeeId);
            paymentRequest.setSupplier(supplier);
        } else if (biz == PaymentRequestBiz.PRODUCTION_ADVANCE) {
            var factory = factoryRepository.require(payeeId);
            paymentRequest.setFactory(factory);
        } else if (biz == PaymentRequestBiz.LOGISTICS || biz == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT) {
            var forwarder = forwarderRepository.require(payeeId);
            paymentRequest.setForwarder(forwarder);
        } else if (biz == PaymentRequestBiz.OTHER_FEE) {
            AssertionUtils.must(payeeType != null, "收款方类型不能为空");
            paymentRequest.setPayeeType(payeeType);
            if (payeeType == PayeeType.SUPPLIER) {
                var supplier = supplierRepository.require(payeeId);
                paymentRequest.setSupplier(supplier);
            } else if (payeeType == PayeeType.FACTORY) {
                var factory = factoryRepository.require(payeeId);
                paymentRequest.setFactory(factory);
            } else if (payeeType == PayeeType.CUSTOMER) {
                var customer = customerRepository.require(payeeId);
                paymentRequest.setCustomer(customer);
            } else if (payeeType == PayeeType.FORWARDER) {
                var forwarder = forwarderRepository.require(payeeId);
                paymentRequest.setForwarder(forwarder);
            } else if (payeeType == PayeeType.THIRD_COMPANY) {
                var thirdCompany = thirdCompanyRepository.require(payeeId);
                paymentRequest.setThirdCompany(thirdCompany);
            }
        } else if (biz == PaymentRequestBiz.SAMPLE_FEE) {
            var supplier = supplierRepository.require(payeeId);
            paymentRequest.setSupplier(supplier);
        } else if (biz == PaymentRequestBiz.TARIFF_SETTLEMENT) {
            var forwarder = forwarderRepository.require(payeeId);
            paymentRequest.setForwarder(forwarder);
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
    public List<PurchaseSettlementDto> listAvailableMaterialSettlements(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getSupplier() != null, "收款方未设置");

        var settlements = materialSettlementRepository.findAvailableForPayment(paymentRequest.getSupplier().getId());
        return settlements.stream().map(materialSettlementConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionSettlementDto> listAvailableProductionSettlements(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getFactory() != null, "收款方未设置");

        var settlements = productionSettlementRepository.findAvailableForPayment(paymentRequest.getFactory().getId());
        return settlements.stream().map(productionSettlementConverter::toQueryResult).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addMaterialSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE, "业务类型不正确");

        var settlement = materialSettlementRepository.require(settlementId);
        settlement.attachToPaymentRequest(paymentRequest);
        materialSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addMaterialSettlements(Long paymentRequestId, List<Long> settlementIds) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE, "业务类型不正确");

        for (Long settlementId : settlementIds) {
            var settlement = materialSettlementRepository.require(settlementId);
            settlement.attachToPaymentRequest(paymentRequest);
            materialSettlementRepository.save(settlement);
        }

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addProductionSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION, "业务类型不正确");

        var settlement = productionSettlementRepository.require(settlementId);
        settlement.attachToPaymentRequest(paymentRequest);
        productionSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addProductionSettlements(Long paymentRequestId, List<Long> settlementIds) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION, "业务类型不正确");

        for (Long settlementId : settlementIds) {
            var settlement = productionSettlementRepository.require(settlementId);
            settlement.attachToPaymentRequest(paymentRequest);
            productionSettlementRepository.save(settlement);
        }

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeMaterialSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var settlement = materialSettlementRepository.require(settlementId);
        Long contractId = settlement.getPurchaseOrder().getId();

        Set<Long> affectedAdvances = new HashSet<>(
            advanceOffsetRepository.findAdvancePaymentRequestIdsBySettlementPaymentRequestIdAndContractId(paymentRequestId, contractId));
        advanceOffsetRepository.deleteBySettlementPaymentRequestIdAndContractId(paymentRequestId, contractId);
        settlementOffsetRepository.deleteBySettlementPaymentRequestIdAndContractId(paymentRequestId, contractId);

        settlement.detachFromPaymentRequest(paymentRequest);
        materialSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        syncAdvancePaymentBalances(affectedAdvances);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeProductionSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var settlement = productionSettlementRepository.require(settlementId);
        Long contractId = settlement.getProductionContract().getId();

        Set<Long> affectedAdvances = new HashSet<>(
            advanceOffsetRepository.findAdvancePaymentRequestIdsBySettlementPaymentRequestIdAndContractId(paymentRequestId, contractId));
        advanceOffsetRepository.deleteBySettlementPaymentRequestIdAndContractId(paymentRequestId, contractId);
        settlementOffsetRepository.deleteBySettlementPaymentRequestIdAndContractId(paymentRequestId, contractId);

        settlement.detachFromPaymentRequest(paymentRequest);
        productionSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        syncAdvancePaymentBalances(affectedAdvances);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto submit(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可提交审批");

        if (paymentRequest.isAdvancePayment()) {
            AssertionUtils.must(paymentRequest.hasContract(), "预付款必须关联合同");
            AssertionUtils.must(paymentRequest.getTotalAmount() != null && paymentRequest.getTotalAmount().compareTo(BigDecimal.ZERO) > 0,
                "预付款金额必须大于0");
        } else if (paymentRequest.isLogisticsPayment()) {
            var deptFees = logisticsBillRequestDeptRepository.findByPaymentRequestId(paymentRequest.getId());
            AssertionUtils.must(!deptFees.isEmpty(), "请添加物流账单");
            paymentManager.recalculateTotalAmount(paymentRequest);
            paymentRequestRepository.save(paymentRequest);
        } else if (paymentRequest.getBiz() == PaymentRequestBiz.OTHER_FEE) {
            var otherFees = otherFeeRepository.findByPaymentRequestId(paymentRequest.getId());
            AssertionUtils.must(!otherFees.isEmpty(), "请添加费用登记");
            recalculateOtherFeeTotalAmount(paymentRequest);
            paymentRequestRepository.save(paymentRequest);
        } else if (paymentRequest.getBiz() == PaymentRequestBiz.SAMPLE_FEE) {
            var sampleApplications = sampleApplicationRepository.findByPaymentRequestId(paymentRequest.getId());
            AssertionUtils.must(!sampleApplications.isEmpty(), "请添加调放样申请");
        } else if (paymentRequest.getBiz() == PaymentRequestBiz.TARIFF_SETTLEMENT) {
            var tariffSettlements = tariffSettlementRepository.findByPaymentRequest_Id(paymentRequest.getId());
            AssertionUtils.must(!tariffSettlements.isEmpty(), "请添加关税结算单");
        } else {
            var hasSettlements = hasSettlements(paymentRequest);
            AssertionUtils.must(hasSettlements, "请添加结算单");
            paymentManager.recalculateTotalAmount(paymentRequest);
            paymentRequestRepository.save(paymentRequest);
            validateSettlementAdvanceOffsets(paymentRequest);
        }

        reviewManager.startReview(paymentRequest);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto confirmPayment(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.getStatus() == PaymentRequestStatus.EFFECTIVE, "只有已生效可确认付款");

        if (!paymentRequest.isAdvancePayment()) {
            paymentManager.recalculateTotalAmount(paymentRequest);
            validateSettlementAdvanceOffsets(paymentRequest);
        }

        // 1. 确认付款状态变更
        paymentRequest.confirmPayment();

        // 2. 处理预付款余额同步或结算付款确认
        if (paymentRequest.isAdvancePayment()) {
            syncAdvancePaymentBalance(paymentRequest.getId());
        } else {
            paymentManager.confirmPaymentSettlements(paymentRequest);
        }

        // 3. 同步关联费用状态（采购结算和加工费结算）
        syncIncludedOtherFeeStatus(paymentRequest);

        paymentRequestRepository.save(paymentRequest);

        return getById(id).orElse(null);
    }

    // 规则：结算付款，关联费用状态变为已付款
    private void syncIncludedOtherFeeStatus(PaymentRequest paymentRequest) {
        if (paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE) {
            var settlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
            for (var settlement : settlements) {
                if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
                    var otherFees = otherFeeRepository.findByIdIn(settlement.getOtherFeeIds());
                    for (var otherFee : otherFees) {
                        otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.ASSOCIATED_PAID);
                        if (!Boolean.TRUE.equals(otherFee.getIsPaid())) {
                            otherFee.setIsPaid(true);
                        }
                        otherFeeRepository.save(otherFee);
                    }
                }
            }
        } else if (paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION) {
            var settlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
            for (var settlement : settlements) {
                if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
                    var otherFees = otherFeeRepository.findByIdIn(settlement.getOtherFeeIds());
                    for (var otherFee : otherFees) {
                        otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.ASSOCIATED_PAID);
                        if (!Boolean.TRUE.equals(otherFee.getIsPaid())) {
                            otherFee.setIsPaid(true);
                        }
                        otherFeeRepository.save(otherFee);
                    }
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto revoke(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        paymentRequest.revoke();
        if (!paymentRequest.isAdvancePayment()) {
            paymentManager.recalculateTotalAmount(paymentRequest);
        }
        reviewManager.revokeReview(paymentRequest);
//        paymentRequestRepository.save(paymentRequest);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var paymentRequest = paymentRequestRepository.require(id);
        AssertionUtils.must(paymentRequest.canDelete(), "只有草稿可删除");

        if (paymentRequest.isAdvancePayment()) {
            var referencedOffsets = advanceOffsetRepository.findByAdvancePaymentRequestId(id);
            AssertionUtils.must(referencedOffsets.isEmpty(),
                "预付款申请已被结算付款申请抵扣引用，无法删除");
        }

        Set<Long> affectedAdvances = new HashSet<>();
        if (!paymentRequest.isAdvancePayment()) {
            affectedAdvances.addAll(advanceOffsetRepository.findAdvancePaymentRequestIdsBySettlementPaymentRequestId(id));
        }

        paymentManager.detachSettlements(paymentRequest);
        settlementOffsetRepository.deleteBySettlementPaymentRequestId(id);
        advanceOffsetRepository.deleteBySettlementPaymentRequestId(id);
        syncAdvancePaymentBalances(affectedAdvances);
        paymentRequestRepository.delete(paymentRequest);
    }

    private boolean hasSettlements(PaymentRequest paymentRequest) {
        if (paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT) {
            var logisticsAcceptanceSettlements = logisticsSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
            return CollUtil.isNotEmpty(logisticsAcceptanceSettlements);
        }
        if (paymentRequest.getBiz() == PaymentRequestBiz.TARIFF_SETTLEMENT) {
            var tariffSettlements = tariffSettlementRepository.findByPaymentRequest_Id(paymentRequest.getId());
            return CollUtil.isNotEmpty(tariffSettlements);
        }
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        return CollUtil.isNotEmpty(materialSettlements) || CollUtil.isNotEmpty(productionSettlements);
    }

    private BigDecimal roundMoney(BigDecimal v) {
        return AmountUtil.roundMoney(v);
    }

    private BigDecimal roundSettlementOffsetAmount(BigDecimal v) {
        return AmountUtil.roundMoney(v);
    }

    private Map<Long, BigDecimal> settlementTotalsByContract(PaymentRequest pr) {
        Map<Long, BigDecimal> map = new LinkedHashMap<>();
        if (pr.getBiz() == PaymentRequestBiz.PURCHASE) {
            for (var s : materialSettlementRepository.findByPaymentRequestId(pr.getId())) {
                map.merge(s.getPurchaseOrder().getId(), roundMoney(s.getTotalAmount()), BigDecimal::add);
            }
        } else if (pr.getBiz() == PaymentRequestBiz.PRODUCTION) {
            for (var s : productionSettlementRepository.findByPaymentRequestId(pr.getId())) {
                map.merge(s.getProductionContract().getId(), roundMoney(s.getTotalAmount()), BigDecimal::add);
            }
        }
        return map;
    }

    private Long advanceContractIdOf(PaymentRequest advancePayment, PaymentRequestBiz settlementBiz) {
        if (settlementBiz == PaymentRequestBiz.PURCHASE) {
            return advancePayment.getPurchaseOrder() != null
                ? advancePayment.getPurchaseOrder().getId() : null;
        }
        return advancePayment.getProductionContract() != null
            ? advancePayment.getProductionContract().getId() : null;
    }

    private List<PaymentRequest> findEligiblePaidAdvances(PaymentRequest pr, Long contractId) {
        if (pr.getBiz() == PaymentRequestBiz.PURCHASE) {
            return paymentRequestRepository.findByBizAndStatusAndPurchaseOrder_IdOrderByIdAsc(
                PaymentRequestBiz.PURCHASE_ADVANCE, PaymentRequestStatus.PAID, contractId);
        }
        return paymentRequestRepository.findByBizAndStatusAndProductionContract_IdOrderByIdAsc(
            PaymentRequestBiz.PRODUCTION_ADVANCE, PaymentRequestStatus.PAID, contractId);
    }

    private BigDecimal sumEligiblePrepaymentPool(List<PaymentRequest> eligible) {
        return eligible.stream()
            .map(this::resolveAdvanceRemaining)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 本结算付款申请场景下的「可抵预付池」：ledger 剩余已含本单抵扣占用，算规则时应加回本单对该预付款的抵扣额，
     * 否则保存后剩余为 0 会导致应抵扣被算成 0。
     */
    private BigDecimal effectiveAdvanceRemainingForSettlement(PaymentRequest advancePaymentRequest, Long settlementPaymentRequestId) {
        BigDecimal ledgerRemaining = resolveAdvanceRemaining(advancePaymentRequest);
        BigDecimal onThisPr = roundMoney(advanceOffsetRepository.sumAmountByAdvancePaymentRequestIdAndSettlementPaymentRequestId(
            advancePaymentRequest.getId(), settlementPaymentRequestId));
        return ledgerRemaining.add(onThisPr);
    }

    private BigDecimal sumEligiblePrepaymentPoolForSettlement(List<PaymentRequest> eligible, Long settlementPaymentRequestId) {
        return eligible.stream()
            .map(adv -> effectiveAdvanceRemainingForSettlement(adv, settlementPaymentRequestId))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 预付款单剩余可抵扣 = 预付金额 − 全系统对该预付款单的抵扣合计（以抵扣明细汇总为准，与 {@link #syncAdvancePaymentBalance} 一致，不读缓存字段）
     */
    private BigDecimal resolveAdvanceRemaining(PaymentRequest advancePaymentRequest) {
        BigDecimal total = roundMoney(advancePaymentRequest.getTotalAmount());
        BigDecimal consumed = roundMoney(advanceOffsetRepository.sumAmountByAdvancePaymentRequestId(advancePaymentRequest.getId()));
        return total.subtract(consumed).max(BigDecimal.ZERO);
    }

    private void syncAdvancePaymentBalance(Long advancePaymentRequestId) {
        var pr = paymentRequestRepository.require(advancePaymentRequestId);
        if (!pr.isAdvancePayment()) {
            return;
        }
        BigDecimal consumed = roundMoney(advanceOffsetRepository.sumAmountByAdvancePaymentRequestId(advancePaymentRequestId));
        BigDecimal total = roundMoney(pr.getTotalAmount());
        pr.setAdvanceConsumedAmount(consumed);
        pr.setAdvanceRemainingAmount(total.subtract(consumed).max(BigDecimal.ZERO));
        paymentRequestRepository.save(pr);
    }

    private void syncAdvancePaymentBalances(Set<Long> advancePaymentRequestIds) {
        if (CollUtil.isEmpty(advancePaymentRequestIds)) {
            return;
        }
        for (Long id : advancePaymentRequestIds) {
            if (id != null) {
                syncAdvancePaymentBalance(id);
            }
        }
    }

    private void validateAdvanceOffsetsDoNotExceedPrepayment(Set<Long> advancePaymentRequestIds) {
        if (CollUtil.isEmpty(advancePaymentRequestIds)) {
            return;
        }
        for (Long id : advancePaymentRequestIds) {
            if (id == null) {
                continue;
            }
            var adv = paymentRequestRepository.require(id);
            if (!adv.isAdvancePayment()) {
                continue;
            }
            BigDecimal sum = roundMoney(advanceOffsetRepository.sumAmountByAdvancePaymentRequestId(id));
            BigDecimal total = roundMoney(adv.getTotalAmount());
            AssertionUtils.must(total.compareTo(sum) >= 0,
                "预付款单「" + adv.getNo() + "」抵扣合计不能超过预付金额「" + total + "」");
        }
    }

    private void rebuildSettlementOffsetAllocations(Long settlementPaymentRequestId) {
        var pr = paymentRequestRepository.require(settlementPaymentRequestId);
        settlementOffsetRepository.deleteBySettlementPaymentRequestId(settlementPaymentRequestId);
        if (pr.getBiz() != PaymentRequestBiz.PURCHASE && pr.getBiz() != PaymentRequestBiz.PRODUCTION) {
            return;
        }
        var advanceOffsets = advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(settlementPaymentRequestId);
        Map<Long, BigDecimal> offsetByContract = new HashMap<>();
        for (var o : advanceOffsets) {
            Long cid = advanceContractIdOf(o.getAdvancePaymentRequest(), pr.getBiz());
            if (cid != null) {
                offsetByContract.merge(cid, roundMoney(o.getAmount()), BigDecimal::add);
            }
        }
        if (pr.getBiz() == PaymentRequestBiz.PURCHASE) {
            persistMaterialSettlementOffsetAllocations(pr, offsetByContract);
        } else {
            persistProductionSettlementOffsetAllocations(pr, offsetByContract);
        }
    }

    private List<BigDecimal> computeProportionalOffsetShares(List<BigDecimal> lineAmounts, BigDecimal gross, BigDecimal pool) {
        pool = roundSettlementOffsetAmount(pool);
        List<BigDecimal> shares = new ArrayList<>();
        if (gross.compareTo(BigDecimal.ZERO) <= 0 || lineAmounts.isEmpty()) {
            for (int i = 0; i < lineAmounts.size(); i++) {
                shares.add(roundSettlementOffsetAmount(BigDecimal.ZERO));
            }
            return shares;
        }
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < lineAmounts.size(); i++) {
            BigDecimal amt = roundMoney(lineAmounts.get(i));
            boolean last = i == lineAmounts.size() - 1;
            BigDecimal share = last
                ? pool.subtract(allocated)
                : pool.multiply(amt).divide(gross, SETTLEMENT_OFFSET_DIVIDE_SCALE, RoundingMode.HALF_UP);
            if (!last) {
                allocated = allocated.add(share);
            }
            if (share.compareTo(amt) > 0) {
                share = amt;
            }
            if (share.compareTo(BigDecimal.ZERO) < 0) {
                share = BigDecimal.ZERO;
            }
            shares.add(roundSettlementOffsetAmount(share));
        }
        return shares;
    }

    private void persistMaterialSettlementOffsetAllocations(PaymentRequest pr, Map<Long, BigDecimal> offsetByContract) {
        var settlements = materialSettlementRepository.findByPaymentRequestId(pr.getId());
        var byContract = settlements.stream().collect(Collectors.groupingBy(s -> s.getPurchaseOrder().getId()));
        for (var e : byContract.entrySet()) {
            var rows = new ArrayList<>(e.getValue());
            rows.sort(Comparator.comparing(PurchaseSettlement::getId, Comparator.nullsLast(Comparator.naturalOrder())));
            BigDecimal pool = offsetByContract.getOrDefault(e.getKey(), BigDecimal.ZERO);
            List<BigDecimal> amounts = rows.stream().map(PurchaseSettlement::getTotalAmount).map(this::roundMoney).toList();
            BigDecimal gross = amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            List<BigDecimal> shares = computeProportionalOffsetShares(amounts, gross, pool);
            for (int i = 0; i < rows.size(); i++) {
                var row = new PaymentRequestSettlementOffset();
                row.setSettlementPaymentRequest(pr);
                row.setSettlementType(PaymentRequestSettlementOffsetKind.MATERIAL_PURCHASE);
                row.setSettlementId(rows.get(i).getId());
                row.setContractId(e.getKey());
                row.setOffsetAmount(shares.get(i));
                settlementOffsetRepository.save(row);
            }
        }
    }

    private void persistProductionSettlementOffsetAllocations(PaymentRequest pr, Map<Long, BigDecimal> offsetByContract) {
        var settlements = productionSettlementRepository.findByPaymentRequestId(pr.getId());
        var byContract = settlements.stream().collect(Collectors.groupingBy(s -> s.getProductionContract().getId()));
        for (var e : byContract.entrySet()) {
            var rows = new ArrayList<>(e.getValue());
            rows.sort(Comparator.comparing(ProductionSettlement::getId, Comparator.nullsLast(Comparator.naturalOrder())));
            BigDecimal pool = offsetByContract.getOrDefault(e.getKey(), BigDecimal.ZERO);
            List<BigDecimal> amounts = rows.stream().map(ProductionSettlement::getTotalAmount).map(this::roundMoney).toList();
            BigDecimal gross = amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            List<BigDecimal> shares = computeProportionalOffsetShares(amounts, gross, pool);
            for (int i = 0; i < rows.size(); i++) {
                var row = new PaymentRequestSettlementOffset();
                row.setSettlementPaymentRequest(pr);
                row.setSettlementType(PaymentRequestSettlementOffsetKind.PRODUCTION);
                row.setSettlementId(rows.get(i).getId());
                row.setContractId(e.getKey());
                row.setOffsetAmount(shares.get(i));
                settlementOffsetRepository.save(row);
            }
        }
    }

    /**
     * 应抵扣：本合同在本付款申请下关联结算金额合计，与「本合同可抵预付总量」（各已付款预付款单剩余可抵扣之和）相比，取较小值。
     * 即本单在该合同上「最多」能抵扣的预付金额：不能超过结算应付规模，也不能超过当前预付池剩余。
     */
    private BigDecimal expectedOffsetTotalForRule(BigDecimal settlementNeed, BigDecimal prepaymentPool) {
        if (prepaymentPool.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (settlementNeed.compareTo(prepaymentPool) > 0) {
            return roundMoney(prepaymentPool);
        }
        return roundMoney(settlementNeed);
    }

    private void validateSettlementAdvanceOffsets(PaymentRequest pr) {
        if (pr.isAdvancePayment()) {
            return;
        }
        if (pr.getBiz() != PaymentRequestBiz.PURCHASE && pr.getBiz() != PaymentRequestBiz.PRODUCTION) {
            return;
        }
        Map<Long, BigDecimal> needByContract = settlementTotalsByContract(pr);
        if (needByContract.isEmpty()) {
            return;
        }
        var offsets = advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(pr.getId());
        Map<Long, BigDecimal> offsetSumByContract = new HashMap<>();
        Map<Long, BigDecimal> offsetSumByAdvance = new HashMap<>();
        for (var o : offsets) {
            AssertionUtils.must(o.getAmount() != null && o.getAmount().compareTo(BigDecimal.ZERO) > 0, "预付款抵扣金额必须大于0");
            var adv = o.getAdvancePaymentRequest();
            AssertionUtils.must(adv.getStatus() == PaymentRequestStatus.PAID, "预付款申请状态不正确");
            Long cid = advanceContractIdOf(adv, pr.getBiz());
            AssertionUtils.must(cid != null, "预付款数据异常");
            AssertionUtils.must(needByContract.containsKey(cid), "预付款抵扣不属于本单关联的结算合同");
            var eligible = findEligiblePaidAdvances(pr, cid);
            if (!eligible.isEmpty()) {
                var eligibleIds = eligible.stream().map(PaymentRequest::getId).collect(Collectors.toSet());
                AssertionUtils.must(eligibleIds.contains(adv.getId()), "预付款单不在本合同或未付款");
            } else {
                AssertionUtils.must(false, "预付款抵扣配置了该合同下无可抵扣的预付款单");
            }
            offsetSumByContract.merge(cid, roundMoney(o.getAmount()), BigDecimal::add);
            offsetSumByAdvance.merge(adv.getId(), roundMoney(o.getAmount()), BigDecimal::add);
        }
        for (var e : offsetSumByAdvance.entrySet()) {
            var adv = paymentRequestRepository.require(e.getKey());
            AssertionUtils.must(roundMoney(adv.getTotalAmount()).compareTo(e.getValue()) >= 0,
                "预付款单「" + adv.getNo() + "」抵扣合计不能超过预付金额");
        }
        for (var e : needByContract.entrySet()) {
            Long contractId = e.getKey();
            BigDecimal need = roundMoney(e.getValue());
            if (need.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var eligible = findEligiblePaidAdvances(pr, contractId);
            if (eligible.isEmpty()) {
                continue;
            }
            BigDecimal pool = sumEligiblePrepaymentPoolForSettlement(eligible, pr.getId());
            BigDecimal expected = expectedOffsetTotalForRule(need, pool);
            BigDecimal got = offsetSumByContract.getOrDefault(contractId, BigDecimal.ZERO);
            AssertionUtils.must(got.compareTo(expected) == 0,
                "合同「" + contractId + "」预付款抵扣须等于「" + expected + "」（结算与预付池孰低规则）");
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestContractAdvanceGroupDto> listContractAdvanceGroups(Long paymentRequestId) {
        var pr = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(!pr.isAdvancePayment(), "业务类型不正确");
        AssertionUtils.must(pr.getBiz() == PaymentRequestBiz.PURCHASE || pr.getBiz() == PaymentRequestBiz.PRODUCTION, "业务类型不正确");
        Map<Long, BigDecimal> totals = settlementTotalsByContract(pr);
        Map<Long, BigDecimal> savedAdvanceByContract = new HashMap<>();
        for (var o : advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequestId)) {
            Long cid = advanceContractIdOf(o.getAdvancePaymentRequest(), pr.getBiz());
            if (cid != null) {
                savedAdvanceByContract.merge(cid, roundMoney(o.getAmount()), BigDecimal::add);
            }
        }
        List<PaymentRequestContractAdvanceGroupDto> list = new ArrayList<>();
        for (var e : totals.entrySet()) {
            Long contractId = e.getKey();
            BigDecimal subtotal = e.getValue();
            var dto = new PaymentRequestContractAdvanceGroupDto();
            dto.setContractId(contractId);
            dto.setSettlementTotalAmount(subtotal);
            if (pr.getBiz() == PaymentRequestBiz.PURCHASE) {
                var c = materialPurchaseContractRepository.require(contractId);
                dto.setContractNo(c.getNo() != null ? c.getNo().toString() : null);
            } else {
                var c = productionContractRepository.require(contractId);
                dto.setContractNo(c.getNo() != null ? c.getNo().toString() : null);
            }
            var eligible = findEligiblePaidAdvances(pr, contractId);
            BigDecimal pool = sumEligiblePrepaymentPoolForSettlement(eligible, paymentRequestId);
            dto.setEligiblePrepaymentTotalAmount(pool);
            dto.setExpectedOffsetTotalAmount(expectedOffsetTotalForRule(roundMoney(subtotal), pool));
            dto.setContractAdvanceOffsetTotalAmount(roundMoney(savedAdvanceByContract.getOrDefault(contractId, BigDecimal.ZERO)));
            dto.setContractSettlementOffsetTotalAmount(roundSettlementOffsetAmount(
                settlementOffsetRepository.sumOffsetAmountByPaymentRequestIdAndContractId(paymentRequestId, contractId)));
            dto.setEligibleAdvances(eligible.stream()
                .map(converter::toAdvanceOptionDto)
                .toList());
            list.add(dto);
        }
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto saveAdvanceOffsets(Long paymentRequestId, List<PaymentRequestAdvanceOffsetSaveItem> items) {
        var pr = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(pr.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(!pr.isAdvancePayment(), "业务类型不正确");
        AssertionUtils.must(pr.getBiz() == PaymentRequestBiz.PURCHASE || pr.getBiz() == PaymentRequestBiz.PRODUCTION, "业务类型不正确");

        Set<Long> affectedAdvances = advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequestId).stream()
            .map(o -> o.getAdvancePaymentRequest().getId())
            .collect(Collectors.toCollection(HashSet::new));

        advanceOffsetRepository.deleteBySettlementPaymentRequestId(paymentRequestId);

        if (CollUtil.isEmpty(items)) {
            paymentManager.recalculateTotalAmount(pr);
            paymentRequestRepository.save(pr);
            syncAdvancePaymentBalances(affectedAdvances);
            rebuildSettlementOffsetAllocations(paymentRequestId);
            return getById(paymentRequestId).orElse(null);
        }

        Map<Long, Set<Long>> eligibleIdsByContract = new HashMap<>();
        for (Long contractId : settlementTotalsByContract(pr).keySet()) {
            eligibleIdsByContract.put(contractId,
                findEligiblePaidAdvances(pr, contractId).stream().map(PaymentRequest::getId).collect(Collectors.toSet()));
        }

        for (var item : items) {
            if (item.getAdvancePaymentRequestId() == null || item.getAmount() == null
                || item.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var adv = paymentRequestRepository.require(item.getAdvancePaymentRequestId());
            Long cid = advanceContractIdOf(adv, pr.getBiz());
            AssertionUtils.must(cid != null, "预付款数据异常");
            var set = eligibleIdsByContract.get(cid);
            AssertionUtils.must(set != null && set.contains(adv.getId()), "预付款单不在本单关联合同或未付款");

            var row = new PaymentRequestAdvanceOffset();
            row.setSettlementPaymentRequest(pr);
            row.setAdvancePaymentRequest(adv);
            row.setAmount(roundMoney(item.getAmount()));
            advanceOffsetRepository.save(row);
            affectedAdvances.add(adv.getId());
        }

        validateAdvanceOffsetsDoNotExceedPrepayment(affectedAdvances);
        paymentManager.recalculateTotalAmount(pr);
        paymentRequestRepository.save(pr);
        syncAdvancePaymentBalances(affectedAdvances);
        rebuildSettlementOffsetAllocations(paymentRequestId);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto autoAllocateAdvanceOffsets(Long paymentRequestId) {
        var pr = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(pr.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(!pr.isAdvancePayment(), "业务类型不正确");
        AssertionUtils.must(pr.getBiz() == PaymentRequestBiz.PURCHASE || pr.getBiz() == PaymentRequestBiz.PRODUCTION, "业务类型不正确");

        Map<Long, BigDecimal> needByContract = settlementTotalsByContract(pr);
        if (needByContract.isEmpty()) {
            Set<Long> affectedAdvances = advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequestId).stream()
                .map(o -> o.getAdvancePaymentRequest().getId())
                .collect(Collectors.toCollection(HashSet::new));
            advanceOffsetRepository.deleteBySettlementPaymentRequestId(paymentRequestId);
            paymentManager.recalculateTotalAmount(pr);
            paymentRequestRepository.save(pr);
            syncAdvancePaymentBalances(affectedAdvances);
            rebuildSettlementOffsetAllocations(paymentRequestId);
            return getById(paymentRequestId).orElse(null);
        }

        Map<Long, List<PaymentRequest>> eligibleByContract = new HashMap<>();
        Map<Long, BigDecimal> poolByContract = new HashMap<>();
        for (var e : needByContract.entrySet()) {
            Long contractId = e.getKey();
            var eligible = findEligiblePaidAdvances(pr, contractId);
            eligibleByContract.put(contractId, eligible);
            poolByContract.put(contractId, sumEligiblePrepaymentPool(eligible));
        }

        Set<Long> affectedAdvances = advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequestId).stream()
            .map(o -> o.getAdvancePaymentRequest().getId())
            .collect(Collectors.toCollection(HashSet::new));

        advanceOffsetRepository.deleteBySettlementPaymentRequestId(paymentRequestId);

        for (var e : needByContract.entrySet()) {
            Long contractId = e.getKey();
            BigDecimal need = roundMoney(e.getValue());
            if (need.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var eligible = eligibleByContract.get(contractId);
            if (eligible == null || eligible.isEmpty()) {
                continue;
            }
            BigDecimal pool = poolByContract.get(contractId);
            if (need.compareTo(pool) > 0) {
                AssertionUtils.must(false,
                    "合同「" + contractId + "」下已付预付款不足以抵扣该合同结算金额，需要: " + need + ", 可用: " + pool);
            }
            BigDecimal remaining = need;
            for (var adv : eligible) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                BigDecimal cap = resolveAdvanceRemaining(adv);
                BigDecimal use = cap.min(remaining);
                if (use.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                var row = new PaymentRequestAdvanceOffset();
                row.setSettlementPaymentRequest(pr);
                row.setAdvancePaymentRequest(adv);
                row.setAmount(use);
                advanceOffsetRepository.save(row);
                affectedAdvances.add(adv.getId());
                remaining = remaining.subtract(use);
            }
            AssertionUtils.must(remaining.compareTo(BigDecimal.ZERO) <= 0,
                "合同「" + contractId + "」下已付预付款不足以抵扣该合同结算金额");
        }

        validateAdvanceOffsetsDoNotExceedPrepayment(affectedAdvances);
        paymentManager.recalculateTotalAmount(pr);
        paymentRequestRepository.save(pr);
        syncAdvancePaymentBalances(affectedAdvances);
        rebuildSettlementOffsetAllocations(paymentRequestId);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto createAdvancePayment(PaymentRequestBiz biz, Long contractId, BigDecimal amount) {
        AssertionUtils.must(biz == PaymentRequestBiz.PURCHASE_ADVANCE || biz == PaymentRequestBiz.PRODUCTION_ADVANCE,
            "业务类型必须为预付款");
        AssertionUtils.must(amount != null && amount.compareTo(BigDecimal.ZERO) > 0,
            "预付款金额必须大于0");
        BigDecimal payAmount = amount;

        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PAYMENT_REQUEST));
        paymentRequest.setBiz(biz);
        paymentRequest.setStatus(PaymentRequestStatus.DRAFT);
        paymentRequest.setTotalAmount(payAmount);

        if (biz == PaymentRequestBiz.PURCHASE_ADVANCE) {
            var contract = materialPurchaseContractRepository.require(contractId);
            AssertionUtils.must(contract.getStatus() == PurchaseOrderStatus.EFFECTIVE,
                "采购单未生效");
            // 规则：只有需要预付的采购单才允许创建预付款申请
            AssertionUtils.must(Boolean.TRUE.equals(contract.getRequiresAdvancePayment()),
                "采购单未启用预付，不允许创建预付款申请");
            AssertionUtils.must(contract.getAdvancePaymentRatio() != null,
                "采购单未设置预付比例，不允许创建预付款申请");
            // 规则：预付款金额 ≤ 合同含税总金额 × 预付比例 / 100
            var maxAdvanceAmount = AmountUtil.roundMoney(
                contract.getAmount().getTotalAmountWithTax()
                    .multiply(contract.getAdvancePaymentRatio())
                    .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP));
            AssertionUtils.must(payAmount.compareTo(maxAdvanceAmount) <= 0,
                "预付款金额不能超过合同含税总金额的" + contract.getAdvancePaymentRatio() + "%（" + maxAdvanceAmount + "元）");

            paymentRequest.setPurchaseOrder(contract);
            paymentRequest.setCompany(contract.getCompany());
            paymentRequest.setSupplier(contract.getSupplier());
            paymentRequest.setCurrency(contract.getCurrency());
            paymentRequest.setPaymentMethod(contract.getPaymentMethod());
            paymentRequest.setContractTotalAmount(contract.getAmount().getTotalAmountWithTax());

            BigDecimal contractTotal = contract.getAmount().getTotalAmountWithTax();
            paymentRequest.setAdvancePaymentRatio(calculateAdvancePaymentRatio(payAmount, contractTotal));
        } else {
            var contract = productionContractRepository.require(contractId);
            AssertionUtils.must(contract.getStatus() == ProductionContractStatus.EFFECTIVE,
                "加工合同未生效");

            paymentRequest.setProductionContract(contract);
            paymentRequest.setCompany(contract.getCompany());
            paymentRequest.setFactory(contract.getPaymentFactory());
            paymentRequest.setCurrency(contract.getPaymentCurrency());
            paymentRequest.setPaymentMethod(contract.getPaymentMethod());
            paymentRequest.setContractTotalAmount(contract.getAmount().getTotalAmountWithTax());

            BigDecimal contractTotal = contract.getAmount().getTotalAmountWithTax();
            paymentRequest.setAdvancePaymentRatio(calculateAdvancePaymentRatio(payAmount, contractTotal));
        }

        paymentRequest.setAdvanceConsumedAmount(roundMoney(BigDecimal.ZERO));
        paymentRequest.setAdvanceRemainingAmount(roundMoney(payAmount));
        paymentRequest.setAdvanceOffsetTotalAmount(null);
        paymentRequestRepository.save(paymentRequest);
        return converter.toDto(paymentRequest);
    }

    /**
     * 计算预付款比例：payAmount / contractTotal * 100，结果保留两位小数并限制在 0~999.99 之间，
     * 避免数据库列 precision=5,scale=2 时出现越界。
     */
    private BigDecimal calculateAdvancePaymentRatio(BigDecimal payAmount, BigDecimal contractTotal) {
        if (payAmount == null || contractTotal == null) {
            return null;
        }
        if (contractTotal.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        // 规则：金额先舍入到2位，比例计算中间精度用2位
        BigDecimal ratio = AmountUtil.roundMoney(payAmount)
            .divide(AmountUtil.roundMoney(contractTotal), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP)
            .multiply(ADVANCE_PAYMENT_RATIO_MULTIPLIER)
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        BigDecimal max = new BigDecimal("999.99");
        if (ratio.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        }
        if (ratio.compareTo(max) > 0) {
            return max;
        }
        return ratio;
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderVo> listAvailableContractsForPurchaseAdvance() {
        var contracts = materialPurchaseContractRepository.findEffectiveContractsForAdvancePayment(
            PurchaseOrderStatus.EFFECTIVE
        );
        return contracts.stream()
            .map(this::toPurchaseOrderVo)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionContractVo> listAvailableContractsForProductionAdvance() {
        var contracts = productionContractRepository.findEffectiveContractsForAdvancePayment(
            ProductionContractStatus.EFFECTIVE
        );
        return contracts.stream()
            .map(this::toProductionContractVo)
            .toList();
    }

    private PurchaseOrderVo toPurchaseOrderVo(PurchaseOrder contract) {
        var vo = new PurchaseOrderVo();
        vo.setId(contract.getId());
        vo.setNo(contract.getNo());
        vo.setSupplierId(contract.getSupplier() != null ? contract.getSupplier().getId() : null);
        vo.setCustomerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null);
        vo.setCompanyId(contract.getCompany() != null ? contract.getCompany().getId() : null);
        vo.setCurrency(contract.getCurrency());
        vo.setTotalAmountWithTax(contract.getAmount().getTotalAmountWithTax());
        vo.setRequiresAdvancePayment(contract.getRequiresAdvancePayment());
        vo.setAdvancePaymentRatio(contract.getAdvancePaymentRatio());
        vo.setAdvanceRemainingPoolAmount(sumRemainingPoolForPurchaseContract(contract.getId()));
        return vo;
    }

    private ProductionContractVo toProductionContractVo(ProductionContract contract) {
        var vo = new ProductionContractVo();
        vo.setId(contract.getId());
        vo.setNo(contract.getNo());
        vo.setProductionFactoryId(contract.getProductionFactory() != null ? contract.getProductionFactory().getId() : null);
        vo.setProductionFactoryName(contract.getProductionFactory() != null ? contract.getProductionFactory().getName() : null);
        vo.setCustomerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null);
        vo.setCustomerName(contract.getCustomer() != null ? contract.getCustomer().getName() : null);
        vo.setPaymentFactoryId(contract.getPaymentFactory() != null ? contract.getPaymentFactory().getId() : null);
        vo.setPaymentFactoryName(contract.getPaymentFactory() != null ? contract.getPaymentFactory().getName() : null);
        vo.setCompanyId(contract.getCompany() != null ? contract.getCompany().getId() : null);
        vo.setCurrency(contract.getPaymentCurrency());
        vo.setTotalAmountWithTax(contract.getAmount().getTotalAmountWithTax());
        vo.setAdvanceRemainingPoolAmount(sumRemainingPoolForProductionContract(contract.getId()));
        return vo;
    }

    private BigDecimal sumRemainingPoolForPurchaseContract(Long contractId) {
        var list = paymentRequestRepository.findByBizAndStatusAndPurchaseOrder_IdOrderByIdAsc(
            PaymentRequestBiz.PURCHASE_ADVANCE, PaymentRequestStatus.PAID, contractId);
        return list.stream().map(this::resolveAdvanceRemaining).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumRemainingPoolForProductionContract(Long contractId) {
        var list = paymentRequestRepository.findByBizAndStatusAndProductionContract_IdOrderByIdAsc(
            PaymentRequestBiz.PRODUCTION_ADVANCE, PaymentRequestStatus.PAID, contractId);
        return list.stream().map(this::resolveAdvanceRemaining).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public List<LogisticsBillRequestDeptDto> listAvailableLogisticsDeptFees(Long companyId, Long forwarderId, String currency) {
        var deptFees = logisticsBillRequestDeptRepository.findByCompanyIdAndIsPaidFalseWithFilters(companyId, forwarderId, currency);
        return logisticsBillRequestConverter.toDeptDtos(deptFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addLogisticsDeptFee(Long paymentRequestId, Long deptFeeId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS, "业务类型不正确");

        var deptFee = logisticsBillRequestDeptRepository.require(deptFeeId);
        AssertionUtils.must(deptFee.getLogisticsBillRequest() != null
            && deptFee.getLogisticsBillRequest().getStatus() == LogisticsBillRequestStatus.SUBMITTED, "账单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(deptFee.getIsPaid()), "部门费用已付款");
        AssertionUtils.must(deptFee.getCompany() != null
            && deptFee.getCompany().getId().equals(paymentRequest.getCompany().getId()), "付款方公司不一致");
        AssertionUtils.must(deptFee.getLogisticsBillRequest().getForwarder() != null
            && deptFee.getLogisticsBillRequest().getForwarder().getId().equals(paymentRequest.getForwarder().getId()), "货代不一致");
        AssertionUtils.must(deptFee.getLogisticsBillRequest().getCurrency() != null
            && deptFee.getLogisticsBillRequest().getCurrency().equals(paymentRequest.getCurrency()), "币种不一致");

        deptFee.setPaymentRequest(paymentRequest);
        logisticsBillRequestDeptRepository.save(deptFee);

        recalculateLogisticsTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeLogisticsDeptFee(Long paymentRequestId, Long deptFeeId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var deptFee = logisticsBillRequestDeptRepository.require(deptFeeId);
        AssertionUtils.must(!Boolean.TRUE.equals(deptFee.getIsPaid()), "部门费用已付款，无法移除");
        deptFee.setPaymentRequest(null);
        logisticsBillRequestDeptRepository.save(deptFee);

        recalculateLogisticsTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    private void recalculateLogisticsTotalAmount(PaymentRequest paymentRequest) {
        var deptFees = logisticsBillRequestDeptRepository.findByPaymentRequestId(paymentRequest.getId());
        BigDecimal total = deptFees.stream()
            .map(LogisticsBillRequestDept::getAmount)
            .filter(Objects::nonNull)
            .map(this::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        paymentRequest.setTotalAmount(total);
    }

    @Transactional(readOnly = true)
    public List<LogisticsSettlementDto> listAvailableLogisticsSettlements(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getForwarder() != null, "收款方未设置");

        var settlements = logisticsSettlementRepository.findAvailableForPayment(
            paymentRequest.getForwarder().getId(),
            paymentRequest.getCurrency()
        );
        return settlements.stream()
            .map(logisticsSettlementConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addLogisticsSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT, "业务类型不正确");

        var settlement = logisticsSettlementRepository.require(settlementId);
        settlement.attachToPaymentRequest(paymentRequest);
        logisticsSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addLogisticsSettlements(Long paymentRequestId, List<Long> settlementIds) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT, "业务类型不正确");

        for (Long settlementId : settlementIds) {
            var settlement = logisticsSettlementRepository.require(settlementId);
            settlement.attachToPaymentRequest(paymentRequest);
            logisticsSettlementRepository.save(settlement);
        }

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeLogisticsSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var settlement = logisticsSettlementRepository.require(settlementId);
        settlement.detachFromPaymentRequest(paymentRequest);
        logisticsSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addOtherFee(Long paymentRequestId, Long otherFeeId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.OTHER_FEE, "业务类型不正确");

        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(otherFee.getStatus() == OtherFeeStatus.SUBMITTED, "费用未提交");
        AssertionUtils.must(!Boolean.TRUE.equals(otherFee.getIsPaid()), "费用已付款");
        AssertionUtils.must(otherFee.getPaymentRequest() == null, "费用已关联其他付款申请");
        AssertionUtils.must(otherFee.getSettlementFeeStatus() == OtherFeeSettlementFeeStatus.NOT_ASSOCIATED, "费用已关联结算，不可单独付款");
        AssertionUtils.must(otherFee.getPayerCompany() != null
            && otherFee.getPayerCompany().getId().equals(paymentRequest.getCompany().getId()), "付款方公司不一致");
        AssertionUtils.must(otherFee.getCurrency() != null
            && otherFee.getCurrency().equals(paymentRequest.getCurrency()), "币种不一致");

        AssertionUtils.must(otherFee.getPayeeType() == paymentRequest.getPayeeType(), "收款方类型不一致");
        AssertionUtils.must(getPayeeId(otherFee) == getPayeeIdByType(paymentRequest), "收款方不一致");

        otherFee.setPaymentRequest(paymentRequest);
        otherFeeRepository.save(otherFee);

        recalculateOtherFeeTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeOtherFee(Long paymentRequestId, Long otherFeeId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(!Boolean.TRUE.equals(otherFee.getIsPaid()), "费用已付款，无法移除");
        otherFee.setPaymentRequest(null);
        otherFeeRepository.save(otherFee);

        recalculateOtherFeeTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<OtherFeeSimpleDto> listAvailableOtherFees(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.OTHER_FEE, "业务类型不正确");

        var payerCompanyId = paymentRequest.getCompany() != null ? paymentRequest.getCompany().getId() : null;
        var currency = paymentRequest.getCurrency();
        var payeeType = paymentRequest.getPayeeType();
        var payeeId = getPayeeIdByType(paymentRequest);

        if (payerCompanyId == null || currency == null || payeeType == null || payeeId == null) {
            return List.of();
        }

        var otherFees = otherFeeRepository.findAvailableForPayment(
            OtherFeeStatus.SUBMITTED, payerCompanyId, currency, payeeType);

        return otherFees.stream()
            .filter(fee -> getPayeeId(fee) != null && getPayeeId(fee).equals(payeeId))
            .map(this::toOtherFeeSimpleDto)
            .toList();
    }

    private OtherFeeSimpleDto toOtherFeeSimpleDto(OtherFee entity) {
        var dto = new OtherFeeSimpleDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setRemark(entity.getRemark());

        if (entity.getPayerCompany() != null) {
            dto.setPayerCompanyId(entity.getPayerCompany().getId());
            dto.setPayerCompanyName(entity.getPayerCompany().getName());
        }

        dto.setPayeeType(entity.getPayeeType());
        dto.setPayeeId(getPayeeId(entity));
        dto.setPayeeName(getPayeeName(entity));

        return dto;
    }

    private String getPayeeName(OtherFee fee) {
        if (fee.getPayeeType() == PayeeType.SUPPLIER && fee.getSupplier() != null) {
            return fee.getSupplier().getShortName() != null ? fee.getSupplier().getShortName() : fee.getSupplier().getName();
        }
        if (fee.getPayeeType() == PayeeType.FACTORY && fee.getFactory() != null) {
            return fee.getFactory().getShortName() != null ? fee.getFactory().getShortName() : fee.getFactory().getName();
        }
        if (fee.getPayeeType() == PayeeType.CUSTOMER && fee.getCustomer() != null) {
            return fee.getCustomer().getShortName() != null ? fee.getCustomer().getShortName() : fee.getCustomer().getName();
        }
        if (fee.getPayeeType() == PayeeType.FORWARDER && fee.getForwarder() != null) {
            return fee.getForwarder().getShortName() != null ? fee.getForwarder().getShortName() : fee.getForwarder().getName();
        }
        if (fee.getPayeeType() == PayeeType.THIRD_COMPANY && fee.getThirdPartyCompany() != null) {
            return fee.getThirdPartyCompany().getShortName() != null ? fee.getThirdPartyCompany().getShortName() : fee.getThirdPartyCompany().getName();
        }
        return null;
    }

    private void recalculateOtherFeeTotalAmount(PaymentRequest paymentRequest) {
        var otherFees = otherFeeRepository.findByPaymentRequestId(paymentRequest.getId());
        BigDecimal total = otherFees.stream()
            .map(OtherFee::getAmount)
            .filter(Objects::nonNull)
            .map(this::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        paymentRequest.setTotalAmount(total);
    }

    private Long getPayeeId(OtherFee fee) {
        if (fee.getPayeeType() == PayeeType.SUPPLIER) return fee.getSupplier() != null ? fee.getSupplier().getId() : null;
        if (fee.getPayeeType() == PayeeType.FACTORY) return fee.getFactory() != null ? fee.getFactory().getId() : null;
        if (fee.getPayeeType() == PayeeType.CUSTOMER) return fee.getCustomer() != null ? fee.getCustomer().getId() : null;
        if (fee.getPayeeType() == PayeeType.FORWARDER) return fee.getForwarder() != null ? fee.getForwarder().getId() : null;
        if (fee.getPayeeType() == PayeeType.THIRD_COMPANY) return fee.getThirdPartyCompany() != null ? fee.getThirdPartyCompany().getId() : null;
        return null;
    }

    private Long getPayeeIdByType(PaymentRequest pr) {
        if (pr.getPayeeType() == PayeeType.SUPPLIER) return pr.getSupplier() != null ? pr.getSupplier().getId() : null;
        if (pr.getPayeeType() == PayeeType.FACTORY) return pr.getFactory() != null ? pr.getFactory().getId() : null;
        if (pr.getPayeeType() == PayeeType.CUSTOMER) return pr.getCustomer() != null ? pr.getCustomer().getId() : null;
        if (pr.getPayeeType() == PayeeType.FORWARDER) return pr.getForwarder() != null ? pr.getForwarder().getId() : null;
        if (pr.getPayeeType() == PayeeType.THIRD_COMPANY) return pr.getThirdCompany() != null ? pr.getThirdCompany().getId() : null;
        return null;
    }

    @Transactional(readOnly = true)
    public List<PurchaseSampleApplicationSimpleDto> listAvailableSampleApplications(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.SAMPLE_FEE, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getSupplier() != null, "收款方未设置");

        var applications = sampleApplicationRepository.findBySupplierIdAndCurrencyAndStatusAndPaymentRequestIdNull(
            paymentRequest.getSupplier().getId(),
            paymentRequest.getCurrency(),
            PurchaseSampleApplicationStatus.APPROVED
        );
        return applications.stream()
            .map(sampleApplicationConverter::toSimpleDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addSampleApplication(Long paymentRequestId, Long applicationId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.SAMPLE_FEE, "业务类型不正确");

        var application = sampleApplicationRepository.require(applicationId);
        AssertionUtils.must(application.getStatus() == PurchaseSampleApplicationStatus.APPROVED, "只有已审批可添加");
        AssertionUtils.must(application.getPaymentRequestId() == null, "已关联其他付款单，不可重复添加");
        AssertionUtils.must(application.getSupplier() != null
            && application.getSupplier().getId().equals(paymentRequest.getSupplier().getId()), "供应商不一致");
        AssertionUtils.must(application.getCurrency() != null
            && application.getCurrency().equals(paymentRequest.getCurrency()), "币种不一致");

        application.setPaymentRequestId(paymentRequest.getId());
        sampleApplicationRepository.save(application);

        recalculateSampleApplicationTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeSampleApplication(Long paymentRequestId, Long applicationId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var application = sampleApplicationRepository.require(applicationId);
        AssertionUtils.must(application.getPaymentRequestId() != null
            && application.getPaymentRequestId().equals(paymentRequest.getId()), "付款单关联不正确");

        application.setPaymentRequestId(null);
        sampleApplicationRepository.save(application);

        recalculateSampleApplicationTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    private void recalculateSampleApplicationTotalAmount(PaymentRequest paymentRequest) {
        var applications = sampleApplicationRepository.findByPaymentRequestId(paymentRequest.getId());
        BigDecimal total = applications.stream()
            .map(PurchaseSampleApplication::getTotalAmount)
            .filter(Objects::nonNull)
            .map(this::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        paymentRequest.setTotalAmount(total);
    }

    // ==================== 关税结算单 ====================

    @Transactional(readOnly = true)
    public List<TariffSettlementDto> listAvailableTariffSettlements(Long paymentRequestId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.TARIFF_SETTLEMENT, "业务类型不正确");
        AssertionUtils.must(paymentRequest.getForwarder() != null, "收款方未设置");

        var settlements = tariffSettlementRepository.findAvailableForPayment(
            paymentRequest.getForwarder().getId(),
            paymentRequest.getCurrency()
        );
        return settlements.stream()
            .map(tariffSettlementConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto addTariffSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");
        AssertionUtils.must(paymentRequest.getBiz() == PaymentRequestBiz.TARIFF_SETTLEMENT, "业务类型不正确");

        var settlement = tariffSettlementRepository.require(settlementId);
        settlement.attachToPaymentRequest(paymentRequest);
        tariffSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto removeTariffSettlement(Long paymentRequestId, Long settlementId) {
        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        AssertionUtils.must(paymentRequest.canEdit(), "只有草稿可编辑");

        var settlement = tariffSettlementRepository.require(settlementId);
        settlement.detachFromPaymentRequest(paymentRequest);
        tariffSettlementRepository.save(settlement);

        paymentManager.recalculateTotalAmount(paymentRequest);
        paymentRequestRepository.save(paymentRequest);

        return getById(paymentRequestId).orElse(null);
    }
}
