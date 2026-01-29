export default interface BulkShipmentCreateCommand {
  type: string;
  customerId: number;
  invoiceNo?: string;
  remark?: string;
}

