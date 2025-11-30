import type {LogisticsCompanyDto} from "@/application/model/dto/LogisticsCompanyDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

export default {

  canDelete(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DRAFT.name;
  },

  canEdit(logisticsCompany: LogisticsCompanyDto) {
    return true;
  },

  canDisable(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.ENABLED.name;
  },

  canEnable(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DISABLED.name;
  },

  canSubmit(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === PartnerStatus.DRAFT.name;
  },

}

