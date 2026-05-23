export interface UpdateCustomsInfoCommand {
  bulkShipments?: Array<BulkShipmentCustomsInfo>;
  materialExports?: Array<MaterialExportCustomsInfo>;
}

export interface BulkShipmentCustomsInfo {
  id?: number;
  itemNo?: number;
  emlHeadId?: number;
  emlItemNo?: number;
}

export interface MaterialExportCustomsInfo {
  id?: number;
  itemNo?: number;
  emlHeadId?: number;
  emlItemNo?: number;
  splitLabel?: string;
}
