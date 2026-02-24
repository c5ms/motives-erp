import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';

export interface BulkShipmentDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  invoiceNo?: string;
  shipDate?: string;
  paymentMethod?: string;
  transportType?: string;
  incoterms?: string;
  productionScheduleId?: number;
  deliveryRequestId?: number;
  deliveryRequest?: Partial<DeliveryRequestDto>;
  deliveryOrderId?: number;
  productionSchedule?: Partial<ProductionScheduleDto>;
  quantity?: number;
  grossWeight?: number;
  netWeight?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  hangingMethod?: string;
  cartonType?: string;
  cartonQuantity?: number;
  totalAmount?: number;
  packing?: string;
  remark?: string;
  status?: string;
  isFinal?: boolean;
  /** 报关委托编号（仅 listBulkShipments 等场景返回） */
  cusExpRequestNo?: string;
}