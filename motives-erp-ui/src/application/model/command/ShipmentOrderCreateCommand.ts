export default interface ShipmentOrderCreateCommand {
  customerId: number;
  category?: string;
  remark?: string;
}
