export interface UpdateBulkShipmentCommand {
  id?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  cartonQuantity?: number;
  packing?: string;
  brand?: string;
  inlandOrigin?: string;
  hsCode?: string;
  remark?: string;
}