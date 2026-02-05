export default interface ShipmentOrderQuery {
  no?: string;
  customerId?: number;
  destinationPort?: string;
  createAtStart?: string;
  createAtEnd?: string;
}
