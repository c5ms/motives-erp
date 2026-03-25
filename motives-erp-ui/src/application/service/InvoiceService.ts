import type {InvoiceDto} from "@/application/model/dto/InvoiceDto.ts";
import InvoiceStatus from "@/application/model/enums/InvoiceStatus.ts";

const InvoiceService = {
  canDelete(row?: InvoiceDto | null) {
    if (!row?.id) return false;
    return row.status === InvoiceStatus.DRAFT.name;
  },

  canSubmit(row?: InvoiceDto | null) {
    if (!row?.id) return false;
    return row.status === InvoiceStatus.DRAFT.name;
  },
};

export default InvoiceService;
