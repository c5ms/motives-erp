import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto.ts';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto.ts';
import type { ProductionSettlementFeeDto } from '@/application/model/dto/ProductionSettlementFeeDto.ts';

export interface ProductionSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  productionContractId?: number;
  productionContract?: Partial<ProductionContractDto>;
  productionFactoryId?: number;
  productionFactory?: Partial<FactoryDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  companyId?: number;
  company?: Partial<CompanyDto>;
  paymentFactoryId?: number;
  paymentFactory?: Partial<FactoryDto>;
  status?: string;
  totalSettledQty?: number;
  totalSettledAmount?: number;
  totalContractFeeAmount?: number;
  totalSettlementFeeAmount?: number;
  totalAmount?: number;
  allocatedAdvanceOffsetAmount?: number;
  netPayableAfterAdvanceOffset?: number;
  contractFeeIds?: Array<number>;
  contractFees?: Array<ProductionContractFeeDto>;
  remark?: string;
  invoiceRemark?: string;
  settlementDate?: string;
  settler?: string;
  shipments?: Array<BulkShipmentDto>;
  settlementFees?: Array<ProductionSettlementFeeDto>;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
  };
  isPaid?: boolean;
}
