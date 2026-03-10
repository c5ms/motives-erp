export interface BulkOrderSaveCommand {
  id?: number;
  orderDate?: string;
  styleId?: number;
  styleDescription?: string;
  po?: string;
  poItem?: string;
  unitPrice?: number;
  deliveryDate?: string;
  deliveryAddress?: string;
  image?: string;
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
