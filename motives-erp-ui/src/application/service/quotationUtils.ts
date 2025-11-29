import type {QuotationDto} from "@/application/model/dto/QuotationDto.ts";

import {QuotationStatus} from "@/application/model/enum/QuotationStatus.ts";

export default {

  canDelete(quotation: QuotationDto) {
    return !!quotation.id && (!quotation.status || quotation.status === QuotationStatus.DRAFT);
  },

  canEdit(quotation: QuotationDto) {
    return !quotation.id || !quotation.status || quotation.status === QuotationStatus.DRAFT;
  },

  canSubmit(quotation: QuotationDto) {
    return !!quotation.id && quotation.status === QuotationStatus.DRAFT;
  }
}

