import type {ThirdPartyCompany} from "@/application/api/thirdPartyCompanyApi.ts";
import {ThirdPartyCompanyStatus} from "@/application/common/enums.ts";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === ThirdPartyCompanyStatus.DRAFT;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompany) {
    return true;
  },

  canSubmit(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === ThirdPartyCompanyStatus.DRAFT;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === ThirdPartyCompanyStatus.ENABLED;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === ThirdPartyCompanyStatus.DISABLED;
  },

}


