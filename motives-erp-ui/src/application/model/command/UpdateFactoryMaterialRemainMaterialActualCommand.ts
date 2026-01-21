export default interface UpdateFactoryMaterialRemainMaterialActualCommand {
  materialId: number;
  actualBaseUnitQty?: number;
  actualPurchaseUnitQty?: number;
  businessDescription?: string;
  factoryDescription?: string;
}

