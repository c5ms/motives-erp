import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { PurchaseRequestDto } from '@/application/model/dto/PurchaseRequestDto.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface StockDto {
  id?: number;
  status?: string;
  stockType?: string;
  unitPrice?: number;
  totalQty?: number;
  availableQty?: number;
  lockedQty?: number;
  totalValue?: number;
  shared?: boolean;
  locked?: boolean;
  stockInTime?: string;
  stockOutTime?: string;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  customer?: Partial<CustomerDto>;
  factory?: Partial<FactoryDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseRequest?: Partial<PurchaseRequestDto>;
  style?: Partial<StyleDto>;
  sampleOrder?: Partial<SampleOrderDto>;
}
