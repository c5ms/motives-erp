import type {SupplierVo} from "../vo/SupplierVo";
import type {CustomerVo} from "../vo/CustomerVo";
import type {MaterialPurchaseContractDto} from "./MaterialPurchaseContractDto";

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
  currency?: string;
  paymentMethod?: string;
  purchaseType?: string;
  materialCategory?: string;
  quantity?: number;
  purpose?: string;
  remark?: string;
  status?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  materialPurchaseContract?: MaterialPurchaseContractDto;
  createAt?: string;
  updateAt?: string;
}

