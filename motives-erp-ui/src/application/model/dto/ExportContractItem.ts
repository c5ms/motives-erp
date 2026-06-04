export interface ExportContractItem {
  id?: number;
  exportContractId?: number;
  itemNo?: number;
  itemDescription?: string;
  quantity?: number;
  unit?: string;
  unitPrice?: number;
  totalPrice?: number;
  materialShipmentId?: number;
  bulkShipmentId?: number;
  po?: string;
  poItem?: string;
}