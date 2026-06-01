import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import ExportOrderStatus from '@/application/model/enums/ExportOrderStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEditWarehouseFields(request: ExportOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ExportOrderStatus.PENDING.name)]);
}

function canDelete(request: ExportOrderDto) {
  return !!request?.$action?.delete;
}

function canComplete(request: ExportOrderDto) {
  return !!request?.$action?.complete;
}

export default {
  canEditWarehouseFields,
  canDelete,
  canComplete,
};
