import type {ThirdPartyCompanyDto} from "@/application/model/dto/ThirdPartyCompanyDto.ts";

import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export default {

  canDelete(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DRAFT;
  },

  canEdit(thirdPartyCompany: ThirdPartyCompanyDto) {
    return true;
  },

  canDisable(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.ENABLED;
  },

  canEnable(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DISABLED;
  },

  canSubmit(thirdPartyCompany: ThirdPartyCompanyDto) {
    return !!thirdPartyCompany.id && thirdPartyCompany.status === PartnerStatus.DRAFT;
  },

}

