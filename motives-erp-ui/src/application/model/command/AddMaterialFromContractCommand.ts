export interface AddMaterialFromContractCommand {
  shipmentOrderId?: number;
  items?: Array<MaterialItem>;
}

export interface MaterialItem {
  purchaseOrderEntryId?: number;
  exportQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
}
