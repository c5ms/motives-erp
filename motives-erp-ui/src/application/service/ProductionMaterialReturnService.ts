import type { ProductionMaterialReturnDto } from '@/application/model/dto/ProductionMaterialReturnDto.ts';

function canEdit(dto: ProductionMaterialReturnDto) {
  return !!dto?.$action?.edit;
}

function canDelete(dto: ProductionMaterialReturnDto) {
  return !!dto?.$action?.delete;
}

function canSubmit(dto: ProductionMaterialReturnDto) {
  return !!dto?.$action?.submit;
}

function canRevoke(dto: ProductionMaterialReturnDto) {
  return !!dto?.$action?.revoke;
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
