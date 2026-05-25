import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';

export interface CustomsAcceptanceDto {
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
  currency?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  remark?: string;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalContainerQuantity?: number;
  totalVolume?: number;
  totalValue?: number;
  invoiceNos?: Array<string>;
  status?: string;
}
