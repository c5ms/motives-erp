export interface PaymentRequestAdvanceOffsetDto {
  id?: number;
  advancePaymentRequestId?: number;
  advanceMaterialPurchaseContractId?: number;
  advanceProductionContractId?: number;
  advancePaymentNo?: string;
  advancePaymentTotalAmount?: number;
  amount?: number;
}
