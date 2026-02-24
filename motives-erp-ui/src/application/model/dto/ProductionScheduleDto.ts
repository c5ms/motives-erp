import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface ProductionScheduleDto {
  id?: number;
  requestId?: number;
  bulkOrderId?: number;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  quantity?: number;
  deliveredQty?: number;
  produced?: number;
  deliveryDate?: string;
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
  unitPrice?: number;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contractNo?: string;
  contractStatus?: string;
  stockStatus?: string;
  isCompleted?: boolean;
  isDelivered?: boolean;
}