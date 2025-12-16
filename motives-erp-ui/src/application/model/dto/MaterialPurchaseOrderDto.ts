import type {SupplierVo} from "../vo/SupplierVo";
import type {CustomerVo} from "../vo/CustomerVo";

export interface MaterialPurchaseOrderDto {
  id?: number;
  version?: number;
  no?: string;
  supplierId?: number;
  supplier?: SupplierVo;
  deliveryDate?: string;
  styleNo?: string;
  customerId?: number;
  customer?: CustomerVo;
  taxRate?: number;
  customContractNo?: string;
  currency?: string;
  paymentMethod?: string;
  purchaseType?: string;
  materialCategory?: string;
  demandQty?: number;
  purpose?: string;
  remark?: string;
  signingPlace?: string;
  clauseId?: number;
  clauseContent?: string;
  status?: string;
  contractStatus?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  createAt?: string;
  updateAt?: string;
}

