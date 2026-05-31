import type { UserDto } from '@/application/model/dto/UserDto';
import { isExisting } from '@/framework/util/Checks.ts';

function canSetGroup(user: UserDto) {
  return isExisting(user.id);
}

export default {
  canSetGroup,
};