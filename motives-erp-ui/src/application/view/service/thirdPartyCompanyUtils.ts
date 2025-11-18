import type {ThirdPartyCompany} from "@/application/api/thirdPartyCompanyApi.ts";
import {ThirdPartyCompanyStatus} from "@/application/common/enums.ts";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompany) {
    return true;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === ThirdPartyCompanyStatus.ENABLED;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === ThirdPartyCompanyStatus.DISABLED;
  },

}


