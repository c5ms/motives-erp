import type CustomerVo from "../vo/CustomerVo";
import type SupplierVo from "../vo/SupplierVo";
import type SettlementOrderDto from "./SettlementOrderDto";

export default interface PurchaseSettlementDto {
  id?: number;
  version?: number;
  purchaseOrderId?: number;
  purchaseOrderNo?: string;
  purchaseContractNo?: string;
  supplier?: SupplierVo | null;
  customer?: CustomerVo | null;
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
  otherFeeSettled?: boolean;
  createAt?: string;
  updateAt?: string;
  orders?: SettlementOrderDto[];
}

