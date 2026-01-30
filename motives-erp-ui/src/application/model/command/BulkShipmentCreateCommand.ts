export default interface BulkShipmentCreateCommand {
  customerId: number;
  invoiceNo?: string;
  remark?: string;
}

