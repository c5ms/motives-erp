import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto.ts";

export interface MaterialPurchaseSettlementPickReceiptItemDto {
  receiptItemId?: number;
  settlementId?: number;
  settlementNo?: string;
  receiptId?: number;
  receiptNo?: string;
  contractNo?: string;
  item?: MaterialPurchaseReceiptItemDto;
}

