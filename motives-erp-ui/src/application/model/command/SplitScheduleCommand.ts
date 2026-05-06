export interface SplitScheduleCommand {
  factoryId?: number;
  deliveryDate?: string;
  currency?: string;
  unitPrice?: number;
  items?: Array<SplitItem>;
}

export interface SplitItem {
  bulkOrderItemId?: number;
  splitQty?: number;
}
