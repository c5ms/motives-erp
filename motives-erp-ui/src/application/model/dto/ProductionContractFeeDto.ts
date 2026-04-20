import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

export interface ProductionContractFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  contractId?: number;
  scheduleId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
  isSettled?: boolean;
  bulkOrderNo?: string;
  bulkOrder?: Partial<BulkOrderDto>;
}
