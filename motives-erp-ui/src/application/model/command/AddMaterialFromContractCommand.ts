export interface AddMaterialFromContractCommand {
  shipmentOrderId?: number;
  items?: Array<MaterialItem>;
}

export interface MaterialItem {
  purchaseScheduleId?: number;
  exportQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
}
