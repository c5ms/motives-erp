import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { SettlementRequestOrderDto } from '@/application/model/dto/SettlementRequestOrderDto.ts';

export interface ProductionSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  productionId?: number;
  productionContractNo?: string;
  productionCustomContractNo?: string;
  factory?: Partial<FactoryDto>;
  customer?: Partial<CustomerDto>;
  type?: string;
  contractAmount?: number;
  totalAmount?: number;
  settlementAmount?: number;
  otherAmount?: number;
  deductionAmount?: number;
  additionAmount?: number;
  paidAmount?: number;
  status?: string;
  currency?: string;
  paymentMethod?: string;
  otherFeeSettled?: boolean;
  orders?: Array<SettlementRequestOrderDto>;
}