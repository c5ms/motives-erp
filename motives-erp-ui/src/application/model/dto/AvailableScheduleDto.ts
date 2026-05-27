export interface AvailableScheduleDto {
  scheduleId?: number;
  contractId?: number;
  contractNo?: string;
  materialId?: number;
  materialCode?: string;
  materialName?: string;
  supplierId?: number;
  supplierShortName?: string;
  styleId?: number;
  styleName?: string;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  factoryId?: number;
  factoryName?: string;
  purchaseQuantity?: number;
  contractUnitPrice?: number;
  purchaseOrderEntryId?: number;
  exportQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
}