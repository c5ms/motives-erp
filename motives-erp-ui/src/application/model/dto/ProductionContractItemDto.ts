import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";

export interface ProductionContractItemDto {
  id?: number;
  version?: number;
  scheduleId: number;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  unitPrice?: number;
  currency?: string;
  quantity?: number;
  totalAmount?: number;
}
