import type {QuotationDto} from "@/application/model/dto/QuotationDto.ts";
import QuotationStatus from "@/application/model/enums/QuotationStatus.ts";

export default {

  canEdit(quotation: QuotationDto) {
    return !quotation.status || quotation.status === QuotationStatus.DRAFT.name;
  },

  canDelete(quotation: QuotationDto) {
    return !!quotation.id && (!quotation.status || quotation.status === QuotationStatus.DRAFT.name);
  },

  canSubmit(quotation: QuotationDto) {
    return !!quotation.id && quotation.status === QuotationStatus.DRAFT.name;
  }
}

