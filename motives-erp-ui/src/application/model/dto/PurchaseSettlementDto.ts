import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SettlementRequestOrderDto } from '@/application/model/dto/SettlementRequestOrderDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface PurchaseSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  purchaseId?: number;
  purchaseCustomContractNo?: string;
  purchaseContractNo?: string;
  supplier?: Partial<SupplierDto>;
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