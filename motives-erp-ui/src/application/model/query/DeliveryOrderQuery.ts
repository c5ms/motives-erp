export default interface DeliveryOrderQuery {
  no?: string;
  customerId?: number;
  destinationPort?: string;
  createAtStart?: string;
  createAtEnd?: string;
}
