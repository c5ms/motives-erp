import type { SettlementRequestOrderItemCommand } from '@/application/model/command/SettlementRequestOrderItemCommand.ts';

export interface SettlementRequestOrderUpdateItemsCommand {
  settlementId?: number;
  settlementOrderId?: number;
  items?: Array<SettlementRequestOrderItemCommand>;
}