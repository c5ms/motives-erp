package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.financial.LogisticsBillRequest;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestDeptRepository;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestRepository;
import com.motiveschina.erp.domain.payment.PaymentRequest;
import com.motiveschina.erp.domain.payment.PaymentRequestAdvanceOffsetRepository;
import com.motiveschina.erp.domain.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlement;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementRepository;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class PaymentRequestManager {

    private final MaterialPurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final DeliveryBookingSettlementRepository deliveryBookingSettlementRepository;
    private final LogisticsBillRequestRepository logisticsBillRequestRepository;
    private final LogisticsBillRequestDeptRepository logisticsBillRequestDeptRepository;
    private final PaymentRequestAdvanceOffsetRepository advanceOffsetRepository;

    /**
     * 采购/加工付款：总金额 = 关联结算单合计 − 本单预付款抵扣合计（即本次尚需实际支付；预付足额冲抵结算时可为 0）。
     * 物流付款：总金额 = 关联部门费用合计。
     * 船务费结算付款：总金额 = 关联船务结算单合计。
     * 预付款申请单：不由此方法改写总金额。
     */
    public void recalculateTotalAmount(PaymentRequest paymentRequest) {
        if (paymentRequest.isAdvancePayment()) {
            return;
        }

        BigDecimal gross = BigDecimal.ZERO;

        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            if (settlement.getTotalAmount() != null) {
                gross = gross.add(settlement.getTotalAmount());
            }
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            if (settlement.getTotalAmount() != null) {
                gross = gross.add(settlement.getTotalAmount());
            }
        }

        var deptFees = logisticsBillRequestDeptRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var deptFee : deptFees) {
            if (deptFee.getAmount() != null) {
                gross = gross.add(deptFee.getAmount());
            }
        }

        var deliveryBookingSettlements = deliveryBookingSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : deliveryBookingSettlements) {
            if (settlement.getTotalAmount() != null) {
                gross = gross.add(settlement.getTotalAmount());
            }
        }

        BigDecimal offsetSum = BigDecimal.ZERO;
        if (paymentRequest.getBiz() == PaymentRequestBiz.PURCHASE || paymentRequest.getBiz() == PaymentRequestBiz.PRODUCTION) {
            for (var o : advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequest.getId())) {
                if (o.getAmount() != null) {
                    offsetSum = offsetSum.add(o.getAmount());
                }
            }
        }

        BigDecimal offsetRounded = offsetSum.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        paymentRequest.setAdvanceOffsetTotalAmount(offsetRounded);

        BigDecimal net = gross.subtract(offsetSum).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            net = BigDecimal.ZERO.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        paymentRequest.setTotalAmount(net);
    }

    public void confirmPaymentSettlements(PaymentRequest paymentRequest) {
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            settlement.markPaid();
            materialSettlementRepository.save(settlement);
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            settlement.markPaid();
            productionSettlementRepository.save(settlement);
        }

        var deliveryBookingSettlements = deliveryBookingSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : deliveryBookingSettlements) {
            settlement.markPaid();
            deliveryBookingSettlementRepository.save(settlement);
        }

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
    }

    public void detachSettlements(PaymentRequest paymentRequest) {
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            settlement.detachFromPaymentRequest(paymentRequest);
            materialSettlementRepository.save(settlement);
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            settlement.detachFromPaymentRequest(paymentRequest);
            productionSettlementRepository.save(settlement);
        }

        var deliveryBookingSettlements = deliveryBookingSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : deliveryBookingSettlements) {
            settlement.detachFromPaymentRequest(paymentRequest);
            deliveryBookingSettlementRepository.save(settlement);
        }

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
    }
}
