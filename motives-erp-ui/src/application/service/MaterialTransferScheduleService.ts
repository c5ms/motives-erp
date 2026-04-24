import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto';
import { isExisting } from '@/framework/util/Checks.ts';

function canDelete(transfer: MaterialTransferScheduleDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  if (transfer.transferStatus === 'ORDER_EFFECTIVE') {
    return false;
  }
  return true;
}

export default {
  canDelete,
};
