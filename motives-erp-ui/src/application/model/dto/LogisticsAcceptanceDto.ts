import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { LogisticsFeeDto } from '@/application/model/dto/LogisticsFeeDto.ts';

export interface LogisticsAcceptanceDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  buyerId?: number;
  buyer?: Partial<CompanyDto>;
  sellerId?: number;
  seller?: Partial<CompanyDto>;
  goodType?: string;
  customsType?: string;
  feeAllocationMethod?: string;
  remark?: string;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalContainerQuantity?: number;
  totalVolume?: number;
  totalValue?: number;
  adjustedTotalValue?: number;
  invoiceNos?: Array<string>;
  status?: string;
  fees?: Array<LogisticsFeeDto>;
}
