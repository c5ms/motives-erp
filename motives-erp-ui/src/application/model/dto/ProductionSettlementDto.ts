import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { ProductionSettlementFeeDto } from '@/application/model/dto/ProductionSettlementFeeDto.ts';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto.ts';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';

export interface ProductionSettlementAction {
  edit?: boolean;
  submit?: boolean;
  revoke?: boolean;
  delete?: boolean;
}

export interface ProductionSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  contractId?: number;
  contract?: Partial<ProductionContractDto>;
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
  /** 保存抵扣后落库的按结算单分摊抵扣额 */
  allocatedAdvanceOffsetAmount?: number;
  /** 付款申请详情中按合同抵扣分摊后的应付 */
  netPayableAfterAdvanceOffset?: number;
  contractFeeIds?: number[];
  contractFees?: ProductionContractFeeDto[];
  remark?: string;
  invoiceRemark?: string;
  settlementDate?: string;
  settler?: string;
  shipments?: BulkShipmentDto[];
  settlementFees?: ProductionSettlementFeeDto[];
  isPaid?: boolean;
  $action?: ProductionSettlementAction;
}
