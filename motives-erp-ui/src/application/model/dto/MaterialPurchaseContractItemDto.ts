import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseContractFeeDto } from '@/application/model/dto/MaterialPurchaseContractFeeDto.ts';
import type { MaterialPurchaseDto } from '@/application/model/dto/MaterialPurchaseDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';

export interface MaterialPurchaseContractItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  contractId?: number;
  purchaseId?: number;
  purchase?: Partial<MaterialPurchaseDto>;
  receiver?: Partial<FactoryDto>;
  material?: Partial<MaterialDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  purchaseAmount?: number;
  extraAmount?: number;
  fees?: Array<MaterialPurchaseContractFeeDto>;
}