import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { SampleGarmentBorrowLineDto } from '@/application/model/dto/SampleGarmentBorrowLineDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto.ts';

export type { SampleGarmentBorrowLineDto } from '@/application/model/dto/SampleGarmentBorrowLineDto.ts';

export interface SampleGarmentBorrowDto {
  id?: number;
  no?: string;
  borrowTarget?: string;
  warehouseId?: number;
  warehouse?: Partial<WarehouseDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  borrower?: string;
  borrowDate?: string;
  reason?: string;
  returnDueDate?: string;
  status?: string;
  borrowQty?: number;
  returnedQty?: number;
  lostQty?: number;
  unreturnedQty?: number;
  lines?: Array<SampleGarmentBorrowLineDto>;
}
