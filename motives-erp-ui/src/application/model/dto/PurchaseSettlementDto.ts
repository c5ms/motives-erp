import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto.ts';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto.ts';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto.ts';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import type { PurchaseOrderFeeDto } from '@/application/model/dto/PurchaseOrderFeeDto.ts';
import type { PurchaseSettlementFeeDto } from '@/application/model/dto/PurchaseSettlementFeeDto.ts';
import type { SettlementReceiptGroupDto } from '@/application/model/dto/SettlementReceiptGroupDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface PurchaseSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<PurchaseOrderDto>;
  status?: string;
  totalSettledAmount?: number;
  totalContractFeeAmount?: number;
  totalSettlementFeeAmount?: number;
  totalAmount?: number;
  allocatedAdvanceOffsetAmount?: number;
  netPayableAfterAdvanceOffset?: number;
  contractFeeIds?: Array<number>;
  otherFeeIds?: Array<number>;
  otherFees?: Array<OtherFeeDto>;
  totalOtherFeeAmount?: number;
  paidOtherFeeOffsetAmount?: number;
  settlementFees?: Array<PurchaseSettlementFeeDto>;
  contractFees?: Array<PurchaseOrderFeeDto>;
  remark?: string;
  invoiceRemark?: string;
  settlementDate?: string;
  settler?: string;
  receipts?: Array<MaterialReceiptDto>;
  receiptGroups?: Array<SettlementReceiptGroupDto>;
  items?: Array<MaterialBatchDto>;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
  };
  isPaid?: boolean;
}
