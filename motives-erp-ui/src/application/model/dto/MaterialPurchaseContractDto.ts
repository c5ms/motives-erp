import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseVo from "../vo/ClauseVo";
import type SupplierVo from "../vo/SupplierVo";
import type CustomerVo from "../vo/CustomerVo";
import type {MaterialPurchaseContractItemDto} from "./MaterialPurchaseContractItemDto.ts";
import type {MaterialPurchaseContractEntryDto} from "./MaterialPurchaseContractEntryDto.ts";
import type {MaterialPurchaseContractItemFeeDto} from "./MaterialPurchaseContractItemFeeDto.ts";
import type {MaterialPurchaseContractReceiveFactoryDto} from "./MaterialPurchaseContractReceiveFactoryDto.ts";

export interface MaterialPurchaseContractDto {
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
  paymentMethod?: string;
  taxRate?: number;
  currency?: string;
  materialCategory?: string;
  materialSource?: string;
  purpose?: string;
  contractTerm?: string;
  incoterms?: string;
  lightSource?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
  items?: MaterialPurchaseContractItemDto[];
  entries?: MaterialPurchaseContractEntryDto[];
  receiveFactories?: MaterialPurchaseContractReceiveFactoryDto[];
  createAt?: string;
  updateAt?: string;
}

