import type MaterialDevOrderDto from "@/application/model/dto/MaterialDevOrderDto.ts";
import { allTrue, anyTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";
import materialDevOrderStatus from "@/application/model/enums/MaterialDevOrderStatus.ts";

function canEdit(row: MaterialDevOrderDto) {
  return anyTrue([
    !row?.id,
    isStatusEqual(row?.status, materialDevOrderStatus.DRAFT),
  ]);
}

function canDelete(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevOrderStatus.DRAFT)]);
}

function canSubmit(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevOrderStatus.DRAFT)]);
}

function canStartProcess(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevOrderStatus.PENDING)]);
}

function canCompleteProcess(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevOrderStatus.DEVELOPING)]);
}

function canHandle(row: MaterialDevOrderDto) {
  return isStatusEqual(row?.status, materialDevOrderStatus.DEVELOPING);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canStartProcess,
  canCompleteProcess,
  canHandle ,
};
