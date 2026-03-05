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
  no?: string;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  contractFileId?: number;
  contractFile?: SysFileDto;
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
  receivingFactoryId?: number;
  receivingFactory?: Partial<FactoryDto>;
  paymentCurrency?: string;
  paymentTerm?: string;
  totalQuantity?: number;
  /** 操作权限（由后端根据状态计算，用于按钮显隐/禁用） */
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
    regenerateContract?: boolean;
  };
}
