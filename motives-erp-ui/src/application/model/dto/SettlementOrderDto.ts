export default interface SettlementOrderDto {
  id?: number;
  version?: number;
  no?: string;
  settlementId?: number;
  paymentOrderId?: number | null;
  type?: string;
  amount?: number | null;
  currency?: string;
  paymentMethod?: string;
  status?: string;
  remark?: string | null;
  createAt?: string;
  updateAt?: string;
}

