import type {Quotation} from "@/application/api/quotationApi.ts";
import {QuotationStatus} from "@/application/common/enums";

export default {

  canDelete(quotation: Quotation) {
    return !!quotation.id && (!quotation.status || quotation.status === QuotationStatus.DRAFT);
  },

  canEdit(quotation: Quotation) {
    return !quotation.id || !quotation.status || quotation.status === QuotationStatus.DRAFT;
  },

  canSubmit(quotation: Quotation) {
    return !!quotation.id && quotation.status === QuotationStatus.DRAFT;
  },

  canEnable(quotation: Quotation) {
    return !!quotation.id && quotation.status === QuotationStatus.DISABLED;
  },

  canDisable(quotation: Quotation) {
    return !!quotation.id && quotation.status === QuotationStatus.EFFECTIVE;
  },

}

