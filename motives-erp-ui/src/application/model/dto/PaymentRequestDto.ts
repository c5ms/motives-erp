import type { CompanyDto } from './CompanyDto';
import type { SupplierDto } from './SupplierDto';
import type { FactoryDto } from './FactoryDto';
import type { MaterialPurchaseSettlementDto } from './MaterialPurchaseSettlementDto';
import type { ProductionSettlementDto } from './ProductionSettlementDto';

export interface PaymentRequestAction {
  edit?: boolean;
  submit?: boolean;
  revoke?: boolean;
  delete?: boolean;
  confirmPayment?: boolean;
}

export interface PaymentRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  biz?: string;
  companyId?: number;
  company?: CompanyDto;
  supplierId?: number;
  supplier?: SupplierDto;
  factoryId?: number;
  factory?: FactoryDto;
  currency?: string;
  paymentMethod?: string;
  totalAmount?: number;
  status?: string;
  submittedAt?: string;
  paidAt?: string;
  remark?: string;
  materialSettlements?: MaterialPurchaseSettlementDto[];
  productionSettlements?: ProductionSettlementDto[];
  $action?: PaymentRequestAction;
}