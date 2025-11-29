import type {LogisticsCompanyDto} from "@/application/model/dto/LogisticsCompanyDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === SysEnums.PartnerStatus.DRAFT;
  },

  canEdit(logisticsCompany: LogisticsCompanyDto) {
    return true;
  },

  canDisable(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === SysEnums.PartnerStatus.ENABLED;
  },

  canEnable(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === SysEnums.PartnerStatus.DISABLED;
  },

  canSubmit(logisticsCompany: LogisticsCompanyDto) {
    return !!logisticsCompany.id && logisticsCompany.status === SysEnums.PartnerStatus.DRAFT;
  },

}

