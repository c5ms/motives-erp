import type { SettlementRequestOrderFeeDetailCommand } from '@/application/model/command/SettlementRequestOrderFeeDetailCommand.ts';

export interface SettlementRequestOrderUpdateFeeDetailsCommand {
  settlementId?: number;
  settlementOrderId?: number;
  items?: Array<SettlementRequestOrderFeeDetailCommand>;
}