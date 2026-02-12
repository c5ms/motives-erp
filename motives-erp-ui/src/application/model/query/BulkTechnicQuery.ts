import BulkTechnicStatus from "@/application/model/enums/BulkTechnicStatus.ts";

export default interface BulkTechnicQuery {
  no?: string;
  styleNo?: string;
  customerId?: number;
  status?: keyof typeof BulkTechnicStatus;
}