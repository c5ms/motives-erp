export default interface DeliveryOrderCreateCommand {
  customerId: number;
  deliveryType?: string;
  remark?: string;
}
