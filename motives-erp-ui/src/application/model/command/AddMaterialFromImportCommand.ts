export interface AddMaterialFromImportCommand {
  shipmentOrderId?: number;
  items?: Array<ImportItem>;
}

export interface ImportItem {
  materialImportId?: number;
  exportQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
}
