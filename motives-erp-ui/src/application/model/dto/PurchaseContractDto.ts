import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseVo from "../vo/ClauseVo";
import type SupplierVo from "../vo/SupplierVo";
import type CustomerVo from "../vo/CustomerVo";
import type {PurchaseContractItemDto} from "./PurchaseContractItemDto";
import type {PurchaseContractSummaryDto} from "./PurchaseContractSummaryDto";
import type {PurchaseContractItemFeeDto} from "./PurchaseContractItemFeeDto.ts";

export interface PurchaseContractDto {
  id?: number;
  version?: number;
  no?: string;
  supplierId?: number;
  supplier?: SupplierVo;
  customerId?: number;
  customer?: CustomerVo;
  contractFileId?: number;
  contractFile?: SysFileDto;
  status?: string;
  settlementStatus?: string;
  companyProfileId?: number;
  companyProfile?: CompanyProfileVo;
  clauseId?: number;
  clause?: ClauseVo;
  clauseContent?: string;
  signingPlace?: string;
  customContractNo?: string;
  paymentMethod?: string;
  taxRate?: number;
  currency?: string;
  materialCategory?: string;
  purchaseType?: string;
  purpose?: string;
  contractTerm?: string;
  incoterms?: string;
  lightSource?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraFeeAmount?: number;
  items?: PurchaseContractItemDto[];
  summaries?: PurchaseContractSummaryDto[];
  itemFees?: PurchaseContractItemFeeDto[];
  createAt?: string;
  updateAt?: string;
}

