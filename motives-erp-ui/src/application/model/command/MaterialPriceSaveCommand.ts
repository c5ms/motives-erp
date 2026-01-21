export default interface MaterialPriceSaveCommand {
  materialId?: number;
  price?: number;
  specialPrice?: boolean;
  exclusive?: boolean;
  customerId?: number;
}
