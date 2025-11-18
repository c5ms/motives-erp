import type {ThirdPartyCompany} from "@/application/api/thirdPartyCompanyApi.ts";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompany) {
    return true;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && !thirdPartyCompany.isDisabled;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompany) {
    return !!thirdPartyCompany.id && !!thirdPartyCompany.isDisabled;
  },

}


