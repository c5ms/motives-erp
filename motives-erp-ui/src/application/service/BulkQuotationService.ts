import type BulkQuotationDto from "@/application/model/dto/BulkQuotationDto.ts";
import QuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";

export default {

  canEdit(quotation: BulkQuotationDto) {
    return !quotation.status || quotation.status === QuotationStatus.DRAFT.name;
  },

  canDelete(quotation: BulkQuotationDto) {
    return !!quotation.id && (!quotation.status || quotation.status === QuotationStatus.DRAFT.name);
  },

  canSubmit(quotation: BulkQuotationDto) {
    return !!quotation.id && quotation.status === QuotationStatus.DRAFT.name;
  }
}

