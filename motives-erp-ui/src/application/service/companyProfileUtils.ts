import type {CompanyProfileDto} from "@/application/model/dto/CompanyProfileDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === SysEnums.CompanyProfileStatus.DRAFT;
  },

  canEdit(companyProfile: CompanyProfileDto) {
    return true;
  },

  canSubmit(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === SysEnums.CompanyProfileStatus.DRAFT;
  },

  canEnable(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === SysEnums.CompanyProfileStatus.DISABLED;
  },

  canDisable(companyProfile: CompanyProfileDto) {
    return !!companyProfile.id && companyProfile.status === SysEnums.CompanyProfileStatus.ENABLED;
  },

}

