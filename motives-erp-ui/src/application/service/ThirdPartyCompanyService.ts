import type {ThirdPartyCompanyDto} from "@/application/model/dto/ThirdPartyCompanyDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DRAFT.name;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompanyDto) {
    return true;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.ENABLED.name;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DISABLED.name;
  },

  canSubmit(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DRAFT.name;
  },

}

