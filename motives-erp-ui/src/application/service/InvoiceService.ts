import type { InvoiceDto } from '@/application/model/dto/InvoiceDto.ts';
import InvoiceStatus from '@/application/model/enums/InvoiceStatus.ts';

const InvoiceService = {
  isDraft(row?: InvoiceDto | null) {
    if (!row) return false;
    return row.status === InvoiceStatus.DRAFT.name;
  },

  canDelete(row?: InvoiceDto | null) {
    if (!row?.id) return false;
    return row.status === InvoiceStatus.DRAFT.name;
  },

  canSubmit(row?: InvoiceDto | null) {
    if (!row?.id) return false;
    return row.status === InvoiceStatus.DRAFT.name;
  },

  canCancel(row?: InvoiceDto | null) {
    if (!row?.id) return false;
    return row.status === InvoiceStatus.SUBMITTED.name;
  },
};

export default InvoiceService;
