import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";

export default {

  canSubmit(material: BulkMaterialDto) {
    return !!material.id && (
      material.status === BulkMaterialStatus.DRAFT.name ||
      material.status === BulkMaterialStatus.CANCELED.name
    );
  },

  canRevoke(material: BulkMaterialDto) {
    return !!material.id && material.status === BulkMaterialStatus.SUBMITTED.name;
  },

  canEdit(material: BulkMaterialDto) {
    return !material.id || (
      material.status === BulkMaterialStatus.DRAFT.name ||
      material.status === BulkMaterialStatus.CANCELED.name
    );
  },

  canDelete(material: BulkMaterialDto) {
    return !!material.id && material.status === BulkMaterialStatus.DRAFT.name;
  },

}

