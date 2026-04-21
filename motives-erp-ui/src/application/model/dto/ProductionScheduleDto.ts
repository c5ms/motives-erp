import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto.ts';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto.ts';
import type { ProductionScheduleItemDto } from '@/application/model/dto/ProductionScheduleItemDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface ProductionScheduleDto {
  id?: number;
  $action?: {
    schedule: boolean;
    submit?: boolean;
    createMaterialReturn: boolean;
    cancelSchedule: boolean;
    report: boolean;
  };
  bulkOrderId?: number;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  sasNptsEmlHeadId?: number;
  sasNptsEmlHeadRcvgdEtpsNm?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  scheduleQty?: number;
  producedQty?: number;
  deliveredQty?: number;
  deliveryDate?: string;
  contractNo?: string;
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
  unitPrice?: number;
  currency?: string;
  productionAmount?: number;
  contract?: Partial<ProductionContractDto>;
  status?: string;
  stockStatus?: string;
  deliveryStatus?: string;
  fees?: Array<ProductionContractFeeDto>;
  extraAmount?: number;
  emlHeadId?: number;
  emlHead?: Partial<SasNptsEmlHeadDto>;
  teamSize?: number;
  teamOutput?: number;
  perCapitaOutput?: number;
  /** 排产明细（按订单条目） */
  items?: Array<ProductionScheduleItemDto>;
}
