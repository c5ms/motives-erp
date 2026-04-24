import type { ClauseDto } from '@/application/model/dto/ClauseDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialPurchaseContractEntryDto } from '@/application/model/dto/MaterialPurchaseContractEntryDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';

export interface MaterialPurchaseContractDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  $action?: {
    edit: boolean;
    submit: boolean;
    delete: boolean;
    review: boolean;
    revoke: boolean;
    regenerateContract: boolean;
  };
  no?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  contractFileId?: number;
  contractFile?: Partial<SysFileDto>;
  status?: string;
  settlementStatus?: string;
  companyId?: number;
  company?: Partial<CompanyDto>;
  clauseId?: number;
  clause?: Partial<ClauseDto>;
  clauseContent?: string;
  signingDate?: string;
  signingPlace?: string;
  paymentMethod?: string;
  taxRate?: number;
  currency?: string;
  materialCategory?: string;
  isCustomerSpecified?: boolean;
  purpose?: string;
  paymentTerm?: string;
  incoterms?: string;
  lightSource?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
  /** 本合同下已付款预付款单剩余可抵扣合计（创建预付款选合同时展示） */
  advanceRemainingPoolAmount?: number;
  entries?: Array<MaterialPurchaseContractEntryDto>;
}
