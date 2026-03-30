import type { InvoiceMatchRequestDto } from "@/application/model/dto/InvoiceMatchRequestDto.ts";
import InvoiceMatchRequestStatus from "@/application/model/enums/InvoiceMatchRequestStatus.ts";

const InvoiceMatchRequestService = {
  canDelete(row: InvoiceMatchRequestDto) {
    return row.status === InvoiceMatchRequestStatus.DRAFT.name;
  },
  canRevoke(row: InvoiceMatchRequestDto) {
    return row.status === InvoiceMatchRequestStatus.EFFECTIVE.name;
  },
  isDraft(row: InvoiceMatchRequestDto | undefined) {
    return row?.status === InvoiceMatchRequestStatus.DRAFT.name;
  },
};

export default InvoiceMatchRequestService;
