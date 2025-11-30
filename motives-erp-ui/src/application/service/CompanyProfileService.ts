import type {CompanyProfileDto} from "@/application/model/dto/CompanyProfileDto.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";

export default {

  canDelete(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DRAFT.name;
  },

  canEdit(companyProfile: CompanyProfileDto) {
    return true;
  },

  canSubmit(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DRAFT.name;
  },

  canEnable(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.DISABLED.name;
  },

  canDisable(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === CompanyProfileStatus.ENABLED.name;
  },

}

