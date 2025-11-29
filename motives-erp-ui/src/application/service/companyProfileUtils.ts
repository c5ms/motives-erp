import type {CompanyProfileDto} from "@/application/model/dto/CompanyProfileDto.ts";

import {CompanyProfileStatus} from "@/application/model/enum/CompanyProfileStatus.ts";

export default {

  canDelete(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DRAFT;
  },

  canEdit(companyProfile: CompanyProfileDto) {
    return true;
  },

  canSubmit(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DRAFT;
  },

  canEnable(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DISABLED;
  },

  canDisable(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.ENABLED;
  },

}

