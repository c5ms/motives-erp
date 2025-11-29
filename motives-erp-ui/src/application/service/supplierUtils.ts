import type {SupplierDto} from "@/application/model/dto/SupplierDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === SysEnums.PartnerStatus.DRAFT;
  },

  canEdit(supplier: SupplierDto) {
    return true;
  },

  canDisable(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === SysEnums.PartnerStatus.ENABLED;
  },

  canEnable(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === SysEnums.PartnerStatus.DISABLED;
  },

  canSubmit(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === SysEnums.PartnerStatus.DRAFT;
  },

}

