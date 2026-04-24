import type { CompanyDto } from './CompanyDto';
import type { SupplierDto } from './SupplierDto';
import type { FactoryDto } from './FactoryDto';
import type { ForwarderDto } from './ForwarderDto';
import type { MaterialPurchaseSettlementDto } from './MaterialPurchaseSettlementDto';
import type { ProductionSettlementDto } from './ProductionSettlementDto';
import type { DeliveryBookingSettlementDto } from './DeliveryBookingSettlementDto';
import type { PaymentRequestAdvanceOffsetDto } from './PaymentRequestAdvanceOffsetDto';
import type { MaterialPurchaseContractDto } from './MaterialPurchaseContractDto';
import type { ProductionContractDto } from './ProductionContractDto';
import type { LogisticsBillRequestDto } from './LogisticsBillRequestDto';
import type { PaymentRequestLogisticsDeptDto } from './PaymentRequestLogisticsDeptDto';
import type { OtherFeeDto } from './OtherFeeDto';

export type PayeeType = 'SUPPLIER' | 'FACTORY' | 'CUSTOMER' | 'FORWARDER' | 'THIRD_COMPANY';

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
  forwarderId?: number;
  forwarder?: ForwarderDto;
  payeeType?: PayeeType;
  payeeId?: number;
  payeeName?: string;
  currency?: string;
  paymentMethod?: string;
  totalAmount?: number;
  /** 预付款抵扣合计（采购/加工付款详情） */
  advanceOffsetTotalAmount?: number;
  /** 预付款申请：已被核销抵扣的合计 */
  advanceConsumedAmount?: number;
  /** 预付款申请：剩余可抵扣金额 */
  advanceRemainingAmount?: number;
  status?: string;
  submittedAt?: string;
  paidAt?: string;
  remark?: string;
  materialPurchaseContractId?: number;
  materialPurchaseContract?: MaterialPurchaseContractDto;
  productionContractId?: number;
  productionContract?: ProductionContractDto;
  advancePaymentRatio?: number;
  contractTotalAmount?: number;
  materialSettlements?: MaterialPurchaseSettlementDto[];
  productionSettlements?: ProductionSettlementDto[];
  deliveryBookingSettlements?: DeliveryBookingSettlementDto[];
  logisticsBillRequests?: LogisticsBillRequestDto[];
  logisticsDepts?: PaymentRequestLogisticsDeptDto[];
  otherFees?: OtherFeeDto[];
  advanceOffsets?: PaymentRequestAdvanceOffsetDto[];
  $action?: PaymentRequestAction;
}
