import type {CompanyProfile} from "@/application/api/companyProfileApi.ts";

export default {

  canDelete(companyProfile: CompanyProfile) {
    return !!companyProfile.id;
  },

  canEdit(companyProfile: CompanyProfile) {
    return true;
  },

  canSetAsDefault(companyProfile: CompanyProfile) {
    return !!companyProfile.id && !companyProfile.isDefault;
  },

}

