import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto.ts";

export interface MaterialPurchaseSettlementInvoiceMatchReceiptItemDto {
  requestId?: number;
  requestNo?: string;
  matchItemId?: number;

  settlementNo?: string;
  receiptNo?: string;
  contractNo?: string;

  receiptItemId?: number;
  item?: MaterialPurchaseReceiptItemDto;

  invoiceDetails?: number[];
}

