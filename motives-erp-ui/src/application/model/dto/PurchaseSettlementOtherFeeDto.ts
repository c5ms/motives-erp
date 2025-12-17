export default interface PurchaseSettlementOtherFeeDto {
  id?: number;
  settlementId?: number;
  feeName?: string;
  styleNo?: string;
  amount?: number | null;
  remark?: string;
}


