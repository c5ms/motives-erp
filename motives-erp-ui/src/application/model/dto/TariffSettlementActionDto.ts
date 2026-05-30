export interface TariffSettlementActionDto {
  edit?: boolean;
  delete?: boolean;
  submit?: boolean;
  revoke?: boolean;
  addShipment?: boolean;
  removeShipment?: boolean;
  attachPayment?: boolean;
  detachPayment?: boolean;
}