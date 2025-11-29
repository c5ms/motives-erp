import type {LogisticsCompanyDto} from "@/application/model/dto/LogisticsCompanyDto";
import {PartnerStatus} from "@/application/common/enums";

export default {

  canDelete(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DRAFT;
  },

  canEdit(logisticsCompany: LogisticsCompanyDto) {
    return true;
  },

  canDisable(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.ENABLED;
  },

  canEnable(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DISABLED;
  },

  canSubmit(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DRAFT;
  },

}

