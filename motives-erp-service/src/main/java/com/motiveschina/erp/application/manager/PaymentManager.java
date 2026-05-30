package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplication;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequest;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDeptRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffsetRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

/**
 * 付款管理器
 * 职责：付款金额计算、付款结算确认、结算解绑
 */
@Component
@RequiredArgsConstructor
public class PaymentManager {

    private final PurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final LogisticsSettlementRepository logisticsSettlementRepository;
    private final TariffSettlementRepository tariffSettlementRepository;
    private final LogisticsBillRequestRepository logisticsBillRequestRepository;
    private final LogisticsBillRequestDeptRepository logisticsBillRequestDeptRepository;
    private final PaymentRequestAdvanceOffsetRepository advanceOffsetRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final PurchaseSampleApplicationRepository sampleApplicationRepository;

    // ==================== 公开方法（付款金额计算） ====================

    /**
     * 重算付款总金额
     * <p>
     * 场景：结算单绑定/解绑、预付款抵扣变更、提交付款申请
     * <br>
     * 流程：计算结算单合计 → 计算预付款抵扣 → 计算净金额 → 设置付款金额
     * </p>
     */
    public void recalculateTotalAmount(PaymentRequest paymentRequest) {
        // 规则：预付款申请不由此方法改写总金额
        if (paymentRequest.isAdvancePayment()) {
            return;
        }

        BigDecimal gross = BigDecimal.ZERO;

        // 1. 采购结算单金额合计 + 已付款费用关联扣除累计
        BigDecimal paidOtherFeeOffsetSum = BigDecimal.ZERO;
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            if (settlement.getTotalAmount() != null) {
                gross = NumberUtil.add(gross, settlement.getTotalAmount());
            }
            if (settlement.getPaidOtherFeeOffsetAmount() != null) {
                paidOtherFeeOffsetSum = NumberUtil.add(paidOtherFeeOffsetSum, settlement.getPaidOtherFeeOffsetAmount());
            }
        }

        // 2. 加工结算单金额合计 + 已付款费用关联扣除累计
        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            if (settlement.getTotalAmount() != null) {
                gross = NumberUtil.add(gross, settlement.getTotalAmount());
            }
            if (settlement.getPaidOtherFeeOffsetAmount() != null) {
                paidOtherFeeOffsetSum = NumberUtil.add(paidOtherFeeOffsetSum, settlement.getPaidOtherFeeOffsetAmount());
            }
        }

        // 3. 物流部门费用合计
        var deptFees = logisticsBillRequestDeptRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var deptFee : deptFees) {
            if (deptFee.getAmount() != null) {
                gross = NumberUtil.add(gross, deptFee.getAmount());
            }
        }

        // 4. 船务结算单金额合计
        var logisticsAcceptanceSettlements = logisticsSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : logisticsAcceptanceSettlements) {
            // 公式：gross += settlement.totalAmount
            if (settlement.getTotalAmount() != null) {
                gross = NumberUtil.add(gross, settlement.getTotalAmount());
            }
        }

        // 5. 调放样申请金额合计
        var sampleApplications = sampleApplicationRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var application : sampleApplications) {
            if (application.getTotalAmount() != null) {
                gross = NumberUtil.add(gross, application.getTotalAmount());
            }
        }

        // 6. 关税结算单金额合计
        var tariffSettlements = tariffSettlementRepository.findByPaymentRequest_Id(paymentRequest.getId());
        for (var settlement : tariffSettlements) {
            if (settlement.getTotalAmount() != null) {
                gross = NumberUtil.add(gross, settlement.getTotalAmount());
            }
        }

        // 7. 计算预付款抵扣（仅采购/加工）
        BigDecimal offsetSum = BigDecimal.ZERO;
        // 规则：仅采购/加工付款计算预付款抵扣
        if (paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE
            || paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION) {
            for (var o : advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequest.getId())) {
                if (o.getAmount() != null) {
                    offsetSum = NumberUtil.add(offsetSum, o.getAmount());
                }
            }
        }

        BigDecimal offsetRounded = offsetSum.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        paymentRequest.setAdvanceOffsetTotalAmount(offsetRounded);

        // 8. 设置已付款费用关联扣除金额
        BigDecimal paidOtherFeeOffsetRounded = paidOtherFeeOffsetSum.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        paymentRequest.setPaidOtherFeeOffsetAmount(paidOtherFeeOffsetRounded);

        // 公式：付款金额 = 结算总金额 - 预付款抵扣 - 已付款费用关联扣除
        BigDecimal net = NumberUtil.sub(gross, offsetSum, paidOtherFeeOffsetSum).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        // 规则：净金额不可为负（预付款抵扣 + 已付款费用关联扣除超过结算金额）
        if (NumberUtil.isLess(net, BigDecimal.ZERO)) {
            throw new IllegalStateException("预付款抵扣 + 已付款费用关联扣除超过结算金额，净金额为负: " + net);
        }
        paymentRequest.setTotalAmount(net);
    }

    // ==================== 公开方法（付款结算确认） ====================

    /**
     * 确认付款结算
     * <p>
     * 场景：付款确认后，标记结算单已付款
     * <br>
     * 流程：标记结算单已付款 → 更新物流账单付款状态（仅物流付款）
     * </p>
     */
    public void confirmPaymentSettlements(PaymentRequest paymentRequest) {
        // 1. 标记采购结算单已付款
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            settlement.markPaid();
            materialSettlementRepository.save(settlement);
        }

        // 2. 标记加工结算单已付款
        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            settlement.markPaid();
            productionSettlementRepository.save(settlement);
        }

        // 3. 标记船务结算单已付款
        var logisticsAcceptanceSettlements = logisticsSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : logisticsAcceptanceSettlements) {
            settlement.markPaid();
            logisticsSettlementRepository.save(settlement);
        }

        // 4. 更新物流账单付款状态（仅物流付款）
        if (paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS) {
            var deptFees = logisticsBillRequestDeptRepository.findByPaymentRequestId(paymentRequest.getId());
            Set<LogisticsBillRequest> billsToUpdate = new HashSet<>();
            for (var deptFee : deptFees) {
                deptFee.setIsPaid(true);
                logisticsBillRequestDeptRepository.save(deptFee);

                if (deptFee.getLogisticsBillRequest() != null) {
                    billsToUpdate.add(deptFee.getLogisticsBillRequest());
                }
            }
            for (var bill : billsToUpdate) {
                bill.updatePaidStatus();
                logisticsBillRequestRepository.save(bill);
            }
        }

        // 5. 更新费用登记付款状态（仅费用登记付款）
        if (paymentRequest.getBiz() == PaymentRequestBiz.OTHER_FEE) {
            var otherFees = otherFeeRepository.findByPaymentRequestId(paymentRequest.getId());
            for (var fee : otherFees) {
                fee.setIsPaid(true);
                otherFeeRepository.save(fee);
            }
        }

        // 6. 标记调放样申请已付款（仅调放样付款）
        if (paymentRequest.getBiz() == PaymentRequestBiz.SAMPLE_FEE) {
            var sampleApplications = sampleApplicationRepository.findByPaymentRequestId(paymentRequest.getId());
            for (var application : sampleApplications) {
                application.markPaid(paymentRequest.getId());
                sampleApplicationRepository.save(application);
            }
        }

        // 7. 标记关税结算单已付款
        var tariffSettlements = tariffSettlementRepository.findByPaymentRequest_Id(paymentRequest.getId());
        for (var settlement : tariffSettlements) {
            settlement.markPaid();
            tariffSettlementRepository.save(settlement);
        }
    }

    // ==================== 公开方法（结算解绑） ====================

    /**
     * 解绑结算单
     * <p>
     * 场景：删除付款申请时，解除结算单关联
     * <br>
     * 流程：解绑结算单 → 重置物流账单付款状态（仅物流付款）
     * </p>
     */
    public void detachSettlements(PaymentRequest paymentRequest) {
        // 1. 解绑采购结算单
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            settlement.detachFromPaymentRequest(paymentRequest);
            materialSettlementRepository.save(settlement);
        }

        // 2. 解绑加工结算单
        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            settlement.detachFromPaymentRequest(paymentRequest);
            productionSettlementRepository.save(settlement);
        }

        // 3. 解绑船务结算单
        var logisticsAcceptanceSettlements = logisticsSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : logisticsAcceptanceSettlements) {
            settlement.detachFromPaymentRequest(paymentRequest);
            logisticsSettlementRepository.save(settlement);
        }

        // 4. 重置物流账单付款状态（仅物流付款）
        if (paymentRequest.getBiz() == PaymentRequestBiz.LOGISTICS) {
            var deptFees = logisticsBillRequestDeptRepository.findByPaymentRequestId(paymentRequest.getId());
            Set<LogisticsBillRequest> billsToUpdate = new HashSet<>();
            for (var deptFee : deptFees) {
                deptFee.setPaymentRequest(null);
                deptFee.setIsPaid(false);
                logisticsBillRequestDeptRepository.save(deptFee);

                if (deptFee.getLogisticsBillRequest() != null) {
                    billsToUpdate.add(deptFee.getLogisticsBillRequest());
                }
            }
            for (var bill : billsToUpdate) {
                bill.updatePaidStatus();
                logisticsBillRequestRepository.save(bill);
            }
        }

        // 5. 解绑费用登记（仅费用登记付款）
        if (paymentRequest.getBiz() == PaymentRequestBiz.OTHER_FEE) {
            var otherFees = otherFeeRepository.findByPaymentRequestId(paymentRequest.getId());
            for (var fee : otherFees) {
                fee.setPaymentRequest(null);
                fee.setIsPaid(false);
                otherFeeRepository.save(fee);
            }
        }

        // 6. 解绑调放样申请（仅调放样付款）
        if (paymentRequest.getBiz() == PaymentRequestBiz.SAMPLE_FEE) {
            var sampleApplications = sampleApplicationRepository.findByPaymentRequestId(paymentRequest.getId());
            for (var application : sampleApplications) {
                application.unmarkPaid();
                sampleApplicationRepository.save(application);
            }
        }

        // 7. 解绑关税结算单
        var tariffSettlements = tariffSettlementRepository.findByPaymentRequest_Id(paymentRequest.getId());
        for (var settlement : tariffSettlements) {
            settlement.revokePayment();
            tariffSettlementRepository.save(settlement);
        }
    }
}
