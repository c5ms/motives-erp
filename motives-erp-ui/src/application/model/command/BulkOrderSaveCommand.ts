export interface BulkOrderSaveCommand {
  id?: number;
  orderDate?: string;
  styleId?: number;
  styleDescription?: string;
  po?: string;
  poItem?: string;
  unitPrice?: number;
  requiredFactoryDate?: string;
  requiredDepartureDate?: string;
  requiredArrivalDate?: string;
  deliveryAddress?: string;
  customerId?: number;
  quotationId?: number;
  currency?: string;
  sizes?: Array<string>;
  color?: string;
  incoterms?: string;
  paymentMethod?: string;
  mainFabric?: string;
  mainComposition?: string;
  takingFactoryId?: number;
  remark?: string;
}
