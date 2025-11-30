import type {SupplierDto} from "@/application/model/dto/SupplierDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

export default {

  canDelete(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT.name;
  },

  canEdit(supplier: SupplierDto) {
    return true;
  },

  canDisable(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.ENABLED.name;
  },

  canEnable(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.DISABLED.name;
  },

  canSubmit(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT.name;
  },

}

