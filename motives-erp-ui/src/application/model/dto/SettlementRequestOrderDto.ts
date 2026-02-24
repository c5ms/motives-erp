export interface SettlementRequestOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  settlementId?: number;
  paymentOrderId?: number;
  type?: string;
  totalAmount?: number;
  amount?: number;
  otherAmount?: number;
  deductionAmount?: number;
  additionAmount?: number;
  currency?: string;
  paymentMethod?: string;
  status?: string;
  hasOtherFee?: boolean;
  remark?: string;
}