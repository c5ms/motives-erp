import type {QuotationDto} from "@/application/model/dto/QuotationDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(quotation: QuotationDto) {
    return !!quotation.id && (!quotation.status || quotation.status === SysEnums.QuotationStatus.DRAFT);
  },

  canEdit(quotation: QuotationDto) {
    return !quotation.id || !quotation.status || quotation.status === SysEnums.QuotationStatus.DRAFT;
  },

  canSubmit(quotation: QuotationDto) {
    return !!quotation.id && quotation.status === SysEnums.QuotationStatus.DRAFT;
  }
}

