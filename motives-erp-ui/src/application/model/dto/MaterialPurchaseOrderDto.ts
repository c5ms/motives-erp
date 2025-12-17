import type {SupplierVo} from "../vo/SupplierVo";
import type {CustomerVo} from "../vo/CustomerVo";
import type CompanyProfileDto from "./CompanyProfileDto";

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
  companyProfileId?: number;
  companyProfile?: CompanyProfileDto;
  taxRate?: number;
  customContractNo?: string;
  currency?: string;
  paymentMethod?: string;
  purchaseType?: string;
  materialCategory?: string;
  quantity?: number;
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

