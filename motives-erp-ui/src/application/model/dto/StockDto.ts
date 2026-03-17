import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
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
  materialPurchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  style?: { id?: number; styleNo?: string; styleName?: string };
  sampleOrder?: { id?: number; no?: string; status?: string; type?: string; result?: string; customer?: { shortName?: string }; style?: { styleName?: string } };
}
