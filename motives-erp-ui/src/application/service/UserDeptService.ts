import type { DingUserDto } from '@/application/model/dto/DingUserDto';
import { isExisting } from '@/framework/util/Checks.ts';

function canSetDept(user: DingUserDto) {
  return isExisting(user.id);
}

export default {
  canSetDept,
};