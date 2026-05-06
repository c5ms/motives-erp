import type { InvoiceMatchRequestItemDto } from '@/application/model/dto/InvoiceMatchRequestItemDto.ts';

export interface InvoiceMatchRequestItemsCommand {
  items?: Array<InvoiceMatchRequestItemDto>;
}
