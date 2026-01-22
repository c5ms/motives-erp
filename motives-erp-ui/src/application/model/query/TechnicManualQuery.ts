import TechnicManualStatus from "@/application/model/enums/TechnicManualStatus.ts";

export default interface TechnicManualQuery {
  no?: string;
  styleNo?: string;
  customerId?: number;
  status?: keyof typeof TechnicManualStatus;
}