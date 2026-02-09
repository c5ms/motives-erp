export default interface SettlementRequestOrderDto {
  id?: number;
  version?: number;
  no?: string;
  settlementId?: number;
  paymentOrderId?: number | null;
  type?: string;
  totalAmount?: number | null;
  amount?: number | null;
  otherAmount?: number | null;
  deductionAmount?: number | null;
  additionAmount?: number | null;
  currency?: string;
  paymentMethod?: string;
  status?: string;
  hasOtherFee?: boolean;
  remark?: string | null;
  createAt?: string;
  updateAt?: string;
}
