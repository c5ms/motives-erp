import type ThirdCompanyDto from "@/application/model/dto/ThirdCompanyDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

export default {

  canDelete(thirdCompany: ThirdCompanyDto) {
    return !!thirdCompany.id && thirdCompany.status === PartnerStatus.DRAFT.name;
  },

  canEdit(thirdCompany: ThirdCompanyDto) {
    return true;
  },

  canDisable(thirdCompany: ThirdCompanyDto) {
    return !!thirdCompany.id && thirdCompany.status === PartnerStatus.ENABLED.name;
  },

  canEnable(thirdCompany: ThirdCompanyDto) {
    return !!thirdCompany.id && thirdCompany.status === PartnerStatus.DISABLED.name;
  },

  canSubmit(thirdCompany: ThirdCompanyDto) {
    return !!thirdCompany.id && thirdCompany.status === PartnerStatus.DRAFT.name;
  },

}
