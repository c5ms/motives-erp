import type {SupplierMaterialDto} from "@/application/model/dto/SupplierMaterialDto.ts";
import SupplierMaterialStatus from "@/application/model/enums/SupplierMaterialStatus.ts";

export default {

  canDelete(supplierMaterial: SupplierMaterialDto) {
    return !!supplierMaterial.id && supplierMaterial.status === SupplierMaterialStatus.DRAFT.name;
  },

  canEdit(supplierMaterial: SupplierMaterialDto) {
    return true;
  },

  canSubmit(supplierMaterial: SupplierMaterialDto) {
    return !!supplierMaterial.id && supplierMaterial.status === SupplierMaterialStatus.DRAFT.name;
  },

  canEnable(supplierMaterial: SupplierMaterialDto) {
    return !!supplierMaterial.id && supplierMaterial.status === SupplierMaterialStatus.DISABLED.name;
  },

  canDisable(supplierMaterial: SupplierMaterialDto) {
    return !!supplierMaterial.id && supplierMaterial.status === SupplierMaterialStatus.ENABLED.name;
  },

}
