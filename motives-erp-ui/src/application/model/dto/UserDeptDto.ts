import type { GroupVo } from '../vo/GroupVo';

export interface UserDeptDto {
  id?: number;
  version?: number;
  userId?: number;
  groupIds?: number[];
  groups?: GroupVo[];
}