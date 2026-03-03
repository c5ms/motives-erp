import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto.ts';

export interface ProductionScheduleDto {
  id?: number;
  bulkOrderId?: number;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  styleId?: number;
  style?: { styleNo?: string };
  quantity?: number;
  deliveredQty?: number;
  deliveryDate?: string;
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
  unitPrice?: number;
  currency?: string;
  productionAmount?: number;
  contractId?: number;
  contractNo?: string;
  status?: string;
  stockStatus?: string;
  isCompleted?: boolean;
  isDelivered?: boolean;
  fees?: Array<ProductionContractFeeDto>;
  extraAmount?: number;
}