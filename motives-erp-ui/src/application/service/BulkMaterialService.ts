import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import SalesOrderMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";

export default {

  canSubmit(material: BulkMaterialDto) {
    return !!material.id && (
      material.status === SalesOrderMaterialStatus.DRAFT.name ||
      material.status === SalesOrderMaterialStatus.CANCELED.name
    );
  },

  canRevoke(material: BulkMaterialDto) {
    return !!material.id && material.status === SalesOrderMaterialStatus.SUBMITTED.name;
  },

  canEdit(material: BulkMaterialDto) {
    return !material.id || (
      material.status === SalesOrderMaterialStatus.DRAFT.name ||
      material.status === SalesOrderMaterialStatus.CANCELED.name
    );
  },

  canDelete(material: BulkMaterialDto) {
    return !!material.id && material.status === SalesOrderMaterialStatus.DRAFT.name;
  },

}

