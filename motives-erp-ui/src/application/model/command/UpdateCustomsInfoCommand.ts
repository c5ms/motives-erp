export interface UpdateCustomsInfoCommand {
  bulkShipments?: Array<BulkShipmentCustomsInfo>;
  materialShipments?: Array<MaterialShipmentCustomsInfo>;
}

export interface BulkShipmentCustomsInfo {
  id?: number;
  itemNo?: number;
  emlHeadId?: number;
  emlItemNo?: number;
}

export interface MaterialShipmentCustomsInfo {
  id?: number;
  itemNo?: number;
  emlHeadId?: number;
  emlItemNo?: number;
  splitLabel?: string;
}
