import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import { allTrue, isExisting } from '@/framework/util/Checks.ts';
import BulkOrderStatus from '@/application/model/enums/BulkOrderStatus.ts';

function canDelete(order?: BulkOrderDto): boolean {
  return allTrue([isExisting(order?.id), order?.status === BulkOrderStatus.DRAFT.name]);
}

export default {
  canDelete,
};
