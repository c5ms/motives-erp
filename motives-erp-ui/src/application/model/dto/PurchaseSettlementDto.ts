export default interface PurchaseSettlementDto {
  id?: number;
  version?: number;
  purchaseOrderId?: number;
  purchaseOrderNo?: string;
  purchaseContractNo?: string;
  type?: string;
  contractAmount?: number | null;
  totalAmount?: number | null;
  deductionAmount?: number | null;
  additionAmount?: number | null;
  payableAmount?: number | null;
  paidAmount?: number | null;
  unpaidAmount?: number | null;
  pendingAmount?: number | null;
  status?: string;
  currency?: string;
  paymentMethod?: string;
  createAt?: string;
  updateAt?: string;
}

