package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.payment.PaymentRequest;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.settlement.ProductionSettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class PaymentRequestManager {

    private final MaterialPurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;

    public void recalculateTotalAmount(PaymentRequest paymentRequest) {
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
    }

    public void revokeSettlements(PaymentRequest paymentRequest) {
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : materialSettlements) {
            if (Boolean.TRUE.equals(settlement.getIsPaid())) {
                settlement.revokePayment();
            } else {
                settlement.detachFromPaymentRequest(paymentRequest);
            }
            materialSettlementRepository.save(settlement);
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        for (var settlement : productionSettlements) {
            if (Boolean.TRUE.equals(settlement.getIsPaid())) {
                settlement.revokePayment();
            } else {
                settlement.detachFromPaymentRequest(paymentRequest);
            }
            productionSettlementRepository.save(settlement);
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
    }
}
