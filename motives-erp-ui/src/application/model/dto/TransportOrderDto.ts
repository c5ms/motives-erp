import type { CompanyDto } from '@/application/model/dto/CompanyDto';
import type { CustomerDto } from '@/application/model/dto/CustomerDto';
import type { TransportFeeDto } from '@/application/model/dto/TransportFeeDto';

export interface TransportOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  companyId?: number;
  companyVo?: Partial<CompanyDto>;
  customerId?: number;
  customerVo?: Partial<CustomerDto>;
  transportMode?: string;
  status?: string;
  departurePlace?: string;
  destinationPlace?: string;
  departureDate?: string;
  arrivalDate?: string;
  remark?: string;
  fees?: Array<TransportFeeDto>;
  $action?: {
    edit?: boolean;
    delete?: boolean;
    complete?: boolean;
    revoke?: boolean;
    editFees?: boolean;
  };
}

export function createEmptyTransportOrderDto(): TransportOrderDto {
  return {
    fees: [],
  };
}