export interface PaymentRequestAdvanceOffsetDto {
  id?: number;
  advancePaymentRequestId?: number;
  advancePurchaseOrderId?: number;
  advanceProductionContractId?: number;
  advancePaymentNo?: string;
  advancePaymentTotalAmount?: number;
  amount?: number;
}
