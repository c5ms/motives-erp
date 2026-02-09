export default interface UpdateProductionStockOrderMaterialActualCommand {
  materialId: number;
  actualBaseUnitQty?: number;
  actualPurchaseUnitQty?: number;
  businessDescription?: string;
  factoryDescription?: string;
}

