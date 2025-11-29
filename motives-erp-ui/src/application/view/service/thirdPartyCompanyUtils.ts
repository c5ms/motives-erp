import type {ThirdPartyCompanyDto} from "@/application/model/dto/ThirdPartyCompanyDto";
import {PartnerStatus} from "@/application/common/enums";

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

