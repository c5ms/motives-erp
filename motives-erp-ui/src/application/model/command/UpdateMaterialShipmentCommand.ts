export interface UpdateMaterialShipmentCommand {
  id?: number;
  exportQuantity?: number;
  brand?: string;
  inlandOrigin?: string;
  hsCode?: string;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
  isSupplierSelfDeclaration?: boolean;
}
