export interface AvailableMaterialRequestQuery {
  includePurchased?: boolean;
  po?: string;
  poItem?: string;
  styleId?: number;
  factoryId?: number;
}