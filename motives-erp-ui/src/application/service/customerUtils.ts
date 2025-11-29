import type {CustomerDto} from "@/application/model/dto/CustomerDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canEdit(customer: CustomerDto) {
    return true;
  },

  canDelete(customer: CustomerDto) {
    return !!customer.id && customer.status === SysEnums.PartnerStatus.DRAFT;
  },

  canSubmit(customer: CustomerDto) {
    return !!customer?.id && customer?.status === SysEnums.PartnerStatus.DRAFT;
  },

  canEnable(customer: CustomerDto) {
    return !!customer?.id && customer?.status === SysEnums.PartnerStatus.DISABLED;
  },

  canDisable(customer: CustomerDto) {
    return !!customer?.id && customer?.status === SysEnums.PartnerStatus.ENABLED;
  },
};



