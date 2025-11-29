import type {QuotationDto} from "@/application/model/dto/QuotationDto";
import {QuotationStatus} from "@/application/common/enums";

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

