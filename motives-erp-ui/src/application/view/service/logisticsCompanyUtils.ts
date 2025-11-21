import type {LogisticsCompany} from "@/application/api/logisticsCompanyApi";
import {PartnerStatus} from "@/application/common/enums";

export default {

  canDelete(logisticsCompany: LogisticsCompany) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DRAFT;
  },

  canEdit(logisticsCompany: LogisticsCompany) {
    return true;
  },

  canDisable(logisticsCompany: LogisticsCompany) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.ENABLED;
  },

  canEnable(logisticsCompany: LogisticsCompany) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DISABLED;
  },

  canSubmit(logisticsCompany: LogisticsCompany) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DRAFT;
  },

}

