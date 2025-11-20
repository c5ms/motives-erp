import type {CompanyProfile} from "@/application/api/companyProfileApi.ts";
import {CompanyProfileStatus} from "@/application/common/enums.ts";

export default {

  canDelete(companyProfile: CompanyProfile) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DRAFT;
  },

  canEdit(companyProfile: CompanyProfile) {
    return true;
  },

  canSubmit(companyProfile: CompanyProfile) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DRAFT;
  },

  canEnable(companyProfile: CompanyProfile) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DISABLED;
  },

  canDisable(companyProfile: CompanyProfile) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.ENABLED;
  },

}

