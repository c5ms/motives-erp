import type { SupplierVo } from "../vo/SupplierVo";
import type { CustomerVo } from "../vo/CustomerVo";
import type { SettlementRequestOrderDto } from "./SettlementRequestOrderDto";

export interface PurchaseSettlementDto {
  id?: number;
  version?: number;
  purchaseId?: number;
  purchaseCustomContractNo?: string;
  purchaseContractNo?: string;
  supplier?: SupplierVo | null;
  customer?: CustomerVo | null;
  type?: string;
  contractAmount?: number | null;
  totalAmount?: number | null;
  settlementAmount?: number | null;
  otherAmount?: number | null;
  deductionAmount?: number | null;
  additionAmount?: number | null;
  paidAmount?: number | null;
  status?: string;
  currency?: string;
  paymentMethod?: string;
  otherFeeSettled?: boolean;
  createAt?: string;
  updateAt?: string;
  orders?: SettlementRequestOrderDto[];
}

