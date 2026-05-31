import type { DingUserDto } from '@/application/model/dto/DingUserDto';
import { isExisting } from '@/framework/util/Checks.ts';

function canSetGroup(user: DingUserDto) {
  return isExisting(user.id);
}

export default {
  canSetGroup,
};