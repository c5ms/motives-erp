import type MaterialSampleOrderDto from "@/application/model/dto/MaterialSampleOrderDto.ts";
import { allTrue, anyTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";
import MaterialSampleOrderStatus from "@/application/model/enums/MaterialSampleOrderStatus.ts";

function canEdit(row: MaterialSampleOrderDto) {
  return anyTrue([
    !row?.id,
    isStatusEqual(row?.status, MaterialSampleOrderStatus.DRAFT),
  ]);
}

function canDelete(row: MaterialSampleOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialSampleOrderStatus.DRAFT)]);
}

function canSubmit(row: MaterialSampleOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialSampleOrderStatus.DRAFT)]);
}

function canStart(row: MaterialSampleOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialSampleOrderStatus.PENDING)]);
}

function canComplete(row: MaterialSampleOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialSampleOrderStatus.DEVELOPING)]);
}

function canHandle(row: MaterialSampleOrderDto) {
  return isStatusEqual(row?.status, MaterialSampleOrderStatus.DEVELOPING);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canStart,
  canComplete,
  canHandle ,
};
