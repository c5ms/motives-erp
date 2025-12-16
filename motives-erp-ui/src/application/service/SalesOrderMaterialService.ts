import type SalesOrderMaterialDto from "@/application/model/dto/SalesOrderMaterialDto.ts";
import SalesOrderMaterialStatus from "@/application/model/enums/SalesOrderMaterialStatus.ts";

export default {

  canSubmit(material: SalesOrderMaterialDto) {
    return !!material.id && (
      material.status === SalesOrderMaterialStatus.DRAFT.name ||
      material.status === SalesOrderMaterialStatus.CANCELED.name
    );
  },

  canRevoke(material: SalesOrderMaterialDto) {
    if (material.acquiredQty??0 > 0) {
      return false;
    }
    return !!material.id && material.status === SalesOrderMaterialStatus.SUBMITTED.name;
  },

  canEdit(material: SalesOrderMaterialDto) {
    return !material.id || (
      material.status === SalesOrderMaterialStatus.DRAFT.name ||
      material.status === SalesOrderMaterialStatus.CANCELED.name
    );
  },

  canDelete(material: SalesOrderMaterialDto) {
    return !!material.id && material.status === SalesOrderMaterialStatus.DRAFT.name;
  },

}

