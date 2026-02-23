import BulkTechnicStatus from "@/application/model/enums/BulkTechnicStatus.ts";

export interface BulkTechnicQuery {
  no?: string;
  styleNo?: string;
  customerId?: number;
  status?: keyof typeof BulkTechnicStatus;
}