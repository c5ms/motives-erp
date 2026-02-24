import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

export interface ProductionContractItemFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  productionContractId?: number;
  productionContractItemId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
  bulkOrderNo?: string;
  bulkOrder?: Partial<BulkOrderDto>;
}