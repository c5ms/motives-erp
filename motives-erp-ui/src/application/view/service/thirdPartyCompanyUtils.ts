import type {ThirdPartyCompany} from "@/application/api/thirdPartyCompanyApi";
import {PartnerStatus} from "@/application/common/enums";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DRAFT;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompany) {
    return true;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.ENABLED;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DISABLED;
  },

  canSubmit(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DRAFT;
  },

}

