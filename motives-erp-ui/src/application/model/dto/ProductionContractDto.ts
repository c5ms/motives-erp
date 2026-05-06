import type { ClauseDto } from '@/application/model/dto/ClauseDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';

export interface ProductionContractDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    revoke?: boolean;
    delete?: boolean;
    regenerateContract?: boolean;
  };
  no?: string;
  productionFactoryId?: number;
  productionFactory?: Partial<FactoryDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  contractFileId?: number;
  contractFile?: Partial<SysFileDto>;
  status?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
  productAmount?: number;
  companyId?: number;
  company?: Partial<CompanyDto>;
  clauseId?: number;
  clause?: Partial<ClauseDto>;
  clauseContent?: string;
  signingPlace?: string;
  signingDate?: string;
  taxRate?: number;
  paymentMethod?: string;
  paymentFactoryId?: number;
  paymentFactory?: Partial<FactoryDto>;
  paymentCurrency?: string;
  paymentTerm?: string;
  totalQuantity?: number;
}
