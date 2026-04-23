import type { BulkMaterialCostDto } from "@/application/model/dto/BulkMaterialCostDto.ts";

export interface MaterialInvoiceCounterpartRegisterItemDto {
  id?: number;
  materialCostId?: number;
  materialCost?: BulkMaterialCostDto;
  counterpartAmount?: number;
  remark?: string;
}