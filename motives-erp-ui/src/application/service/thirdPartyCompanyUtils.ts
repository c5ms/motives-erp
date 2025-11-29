import type {ThirdPartyCompanyDto} from "@/application/model/dto/ThirdPartyCompanyDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === SysEnums.PartnerStatus.DRAFT;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompanyDto) {
    return true;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === SysEnums.PartnerStatus.ENABLED;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === SysEnums.PartnerStatus.DISABLED;
  },

  canSubmit(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === SysEnums.PartnerStatus.DRAFT;
  },

}

